-- ============================================================================
-- Migration 005: Promo codes table, admin audit log, period analytics,
--                product snapshot restore, bulk stock, AI rate limiting
-- ============================================================================

-- 1. PROMO CODES
create table if not exists public.promo_codes (
  id uuid primary key default gen_random_uuid(),
  code text not null unique,
  discount_type text not null check (discount_type in ('percent', 'fixed')),
  discount_value integer not null check (discount_value > 0),
  min_order_kzt integer not null default 0 check (min_order_kzt >= 0),
  max_uses integer check (max_uses is null or max_uses > 0),
  max_uses_per_user integer not null default 1 check (max_uses_per_user > 0),
  used_count integer not null default 0 check (used_count >= 0),
  expires_at timestamptz,
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.promo_code_usages (
  id uuid primary key default gen_random_uuid(),
  promo_code_id uuid not null references public.promo_codes(id) on delete cascade,
  user_id uuid not null references public.profiles(id) on delete cascade,
  order_id uuid references public.orders(id) on delete set null,
  discount_kzt integer not null default 0 check (discount_kzt >= 0),
  created_at timestamptz not null default now()
);

create index if not exists idx_promo_usages_code_user on public.promo_code_usages(promo_code_id, user_id);
create index if not exists idx_promo_usages_order_id on public.promo_code_usages(order_id);

insert into public.promo_codes (code, discount_type, discount_value, min_order_kzt, max_uses_per_user, is_active)
values
  ('CELIA10', 'percent', 10, 0, 5, true),
  ('WELCOME', 'fixed', 2000, 15000, 1, true),
  ('SATBAYEV', 'percent', 15, 0, 3, true)
on conflict (code) do nothing;

alter table public.promo_codes enable row level security;
alter table public.promo_code_usages enable row level security;

drop policy if exists "promo_codes_admin_all" on public.promo_codes;
create policy "promo_codes_admin_all" on public.promo_codes
  for all to authenticated
  using ((select public.is_admin()))
  with check ((select public.is_admin()));

drop policy if exists "promo_code_usages_admin_select" on public.promo_code_usages;
create policy "promo_code_usages_admin_select" on public.promo_code_usages
  for select to authenticated
  using ((select public.is_admin()));

grant select, insert, update, delete on public.promo_codes to authenticated;
grant select on public.promo_code_usages to authenticated;

create or replace function public.validate_promo_code(
  p_code text,
  p_subtotal integer
)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_user_id uuid := (select auth.uid());
  v_clean text := upper(trim(coalesce(p_code, '')));
  v_promo public.promo_codes;
  v_user_uses integer := 0;
  v_discount integer := 0;
begin
  if v_user_id is null then
    return jsonb_build_object(
      'valid', false,
      'code', v_clean,
      'discount_kzt', 0,
      'error_message', 'Требуется авторизация'
    );
  end if;

  if v_clean = '' then
    return jsonb_build_object(
      'valid', false,
      'code', '',
      'discount_kzt', 0,
      'error_message', 'Введите промокод'
    );
  end if;

  select * into v_promo
  from public.promo_codes
  where upper(code) = v_clean and is_active = true;

  if not found then
    return jsonb_build_object(
      'valid', false,
      'code', v_clean,
      'discount_kzt', 0,
      'error_message', 'Промокод не найден или отключён'
    );
  end if;

  if v_promo.expires_at is not null and v_promo.expires_at < now() then
    return jsonb_build_object(
      'valid', false,
      'code', v_promo.code,
      'discount_kzt', 0,
      'error_message', 'Срок действия промокода истёк'
    );
  end if;

  if coalesce(p_subtotal, 0) < v_promo.min_order_kzt then
    return jsonb_build_object(
      'valid', false,
      'code', v_promo.code,
      'discount_kzt', 0,
      'error_message', format('Минимальная сумма заказа для %s — %s ТГ', v_promo.code, v_promo.min_order_kzt)
    );
  end if;

  if v_promo.max_uses is not null and v_promo.used_count >= v_promo.max_uses then
    return jsonb_build_object(
      'valid', false,
      'code', v_promo.code,
      'discount_kzt', 0,
      'error_message', 'Лимит использований промокода исчерпан'
    );
  end if;

  select count(*) into v_user_uses
  from public.promo_code_usages
  where promo_code_id = v_promo.id and user_id = v_user_id;

  if v_user_uses >= v_promo.max_uses_per_user then
    return jsonb_build_object(
      'valid', false,
      'code', v_promo.code,
      'discount_kzt', 0,
      'error_message', 'Вы уже использовали этот промокод максимальное число раз'
    );
  end if;

  if v_promo.discount_type = 'percent' then
    v_discount := round(greatest(0, p_subtotal) * (least(100, v_promo.discount_value) / 100.0))::int;
  else
    v_discount := least(v_promo.discount_value, greatest(0, p_subtotal));
  end if;

  return jsonb_build_object(
    'valid', true,
    'code', v_promo.code,
    'discount_kzt', v_discount,
    'discount_type', v_promo.discount_type,
    'discount_value', v_promo.discount_value,
    'error_message', ''
  );
end;
$$;

revoke execute on function public.validate_promo_code(text, integer) from public, anon;
grant execute on function public.validate_promo_code(text, integer) to authenticated;

create or replace function public.checkout_cart(
  p_delivery_city text default 'Almaty',
  p_delivery_address text default 'Стандартная доставка',
  p_recipient_name text default '',
  p_recipient_phone text default '',
  p_delivery_method text default 'courier',
  p_payment_method text default 'kaspi',
  p_promo_code text default null,
  p_comment text default ''
)
returns public.orders
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_user_id uuid := (select auth.uid());
  v_subtotal integer := 0;
  v_delivery_fee integer := 0;
  v_discount integer := 0;
  v_final_total integer := 0;
  v_summary text := '';
  v_promo_code text := null;
  v_promo_rec public.promo_codes;
  v_user_uses integer := 0;
  v_method text;
  v_payment text;
  v_order public.orders;
  v_item record;
begin
  if v_user_id is null then
    raise exception 'Необходима авторизация для оформления заказа';
  end if;

  if not exists (select 1 from public.cart_items where user_id = v_user_id) then
    raise exception 'Корзина пуста';
  end if;

  for v_item in
    select
      c.quantity,
      p.id as product_id,
      p.name as product_name,
      p.price_kzt,
      p.stock
    from public.cart_items c
    join public.products p on p.id = c.product_id
    where c.user_id = v_user_id
    for update of p
  loop
    if v_item.stock < v_item.quantity then
      raise exception 'Недостаточно товара "%" на складе (доступно: %)', v_item.product_name, v_item.stock;
    end if;

    v_subtotal := v_subtotal + (v_item.price_kzt * v_item.quantity);
    if v_summary <> '' then
      v_summary := v_summary || ', ';
    end if;
    v_summary := v_summary || v_item.product_name || ' × ' || v_item.quantity;
  end loop;

  v_method := coalesce(nullif(trim(p_delivery_method), ''), 'courier');
  if v_method not in ('courier', 'pickup', 'kz_post') then
    v_method := 'courier';
  end if;

  v_payment := coalesce(nullif(trim(p_payment_method), ''), 'kaspi');
  if v_payment not in ('kaspi', 'card', 'cash') then
    v_payment := 'kaspi';
  end if;

  v_delivery_fee := case
    when v_method = 'pickup' then 0
    when v_method = 'kz_post' then 2000
    else case when v_subtotal >= 30000 then 0 else 1500 end
  end;

  v_promo_code := nullif(upper(trim(coalesce(p_promo_code, ''))), '');
  if v_promo_code is not null then
    select * into v_promo_rec
    from public.promo_codes
    where upper(code) = v_promo_code and is_active = true
    for update;

    if found then
      select count(*) into v_user_uses
      from public.promo_code_usages
      where promo_code_id = v_promo_rec.id and user_id = v_user_id;

      if (v_promo_rec.expires_at is null or v_promo_rec.expires_at >= now())
         and v_subtotal >= v_promo_rec.min_order_kzt
         and (v_promo_rec.max_uses is null or v_promo_rec.used_count < v_promo_rec.max_uses)
         and v_user_uses < v_promo_rec.max_uses_per_user then
        if v_promo_rec.discount_type = 'percent' then
          v_discount := round(v_subtotal * (least(100, v_promo_rec.discount_value) / 100.0))::int;
        else
          v_discount := least(v_promo_rec.discount_value, v_subtotal);
        end if;
        v_promo_code := v_promo_rec.code;
      else
        v_promo_code := null;
        v_promo_rec.id := null;
      end if;
    else
      v_promo_code := null;
    end if;
  end if;

  v_final_total := greatest(0, v_subtotal - v_discount + v_delivery_fee);

  insert into public.orders (
    order_number,
    user_id,
    total_kzt,
    status,
    delivery_city,
    delivery_address,
    items_summary,
    recipient_name,
    recipient_phone,
    delivery_method,
    payment_method,
    promo_code,
    delivery_fee_kzt,
    discount_kzt,
    comment
  )
  values (
    'ORD-' || lpad(nextval('public.order_number_seq')::text, 5, '0'),
    v_user_id,
    v_final_total,
    'Оформлен',
    coalesce(nullif(trim(p_delivery_city), ''), 'Almaty'),
    coalesce(nullif(trim(p_delivery_address), ''), 'Стандартная доставка'),
    v_summary,
    coalesce(trim(p_recipient_name), ''),
    coalesce(trim(p_recipient_phone), ''),
    v_method,
    v_payment,
    v_promo_code,
    v_delivery_fee,
    v_discount,
    coalesce(trim(p_comment), '')
  )
  returning * into v_order;

  if v_promo_code is not null and v_promo_rec.id is not null then
    update public.promo_codes
    set used_count = used_count + 1,
        updated_at = now()
    where id = v_promo_rec.id;

    insert into public.promo_code_usages (promo_code_id, user_id, order_id, discount_kzt)
    values (v_promo_rec.id, v_user_id, v_order.id, v_discount);
  end if;

  insert into public.order_items (order_id, product_id, product_name, price_at_purchase, quantity)
  select
    v_order.id,
    p.id,
    p.name,
    p.price_kzt,
    c.quantity
  from public.cart_items c
  join public.products p on p.id = c.product_id
  where c.user_id = v_user_id;

  update public.products p
  set stock = p.stock - c.quantity,
      updated_at = now()
  from public.cart_items c
  where c.product_id = p.id
    and c.user_id = v_user_id;

  delete from public.cart_items where user_id = v_user_id;

  return v_order;
end;
$$;

revoke execute on function public.checkout_cart(text, text, text, text, text, text, text, text) from public, anon;
grant execute on function public.checkout_cart(text, text, text, text, text, text, text, text) to authenticated;

-- 2. ADMIN AUDIT LOGS
create table if not exists public.admin_audit_logs (
  id uuid primary key default gen_random_uuid(),
  actor_id uuid references public.profiles(id) on delete set null,
  actor_email text not null default '',
  action text not null,
  entity_type text not null,
  entity_id text not null,
  entity_name text not null default '',
  old_data jsonb,
  new_data jsonb,
  created_at timestamptz not null default now()
);

create index if not exists idx_admin_audit_created_at on public.admin_audit_logs(created_at desc);
create index if not exists idx_admin_audit_entity on public.admin_audit_logs(entity_type, entity_id, created_at desc);

alter table public.admin_audit_logs enable row level security;

drop policy if exists "admin_audit_logs_admin_select" on public.admin_audit_logs;
create policy "admin_audit_logs_admin_select" on public.admin_audit_logs
  for select to authenticated
  using ((select public.is_admin()));

grant select on public.admin_audit_logs to authenticated;

create or replace function public.log_product_audit()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_actor_id uuid := (select auth.uid());
  v_actor_email text := '';
  v_old jsonb;
  v_new jsonb;
begin
  if v_actor_id is not null then
    select coalesce(email, '') into v_actor_email from public.profiles where id = v_actor_id;
  else
    v_actor_email := 'system';
  end if;

  if tg_op = 'INSERT' then
    v_new := jsonb_build_object(
      'name', new.name,
      'brand', new.brand,
      'price_kzt', new.price_kzt,
      'old_price_kzt', new.old_price_kzt,
      'stock', new.stock,
      'description', new.description,
      'is_active', new.is_active
    );
    insert into public.admin_audit_logs (actor_id, actor_email, action, entity_type, entity_id, entity_name, old_data, new_data)
    values (v_actor_id, v_actor_email, 'product_create', 'product', new.id::text, new.name, null, v_new);
    return new;
  elsif tg_op = 'UPDATE' then
    if old.name is not distinct from new.name
       and old.brand is not distinct from new.brand
       and old.price_kzt is not distinct from new.price_kzt
       and old.old_price_kzt is not distinct from new.old_price_kzt
       and old.stock is not distinct from new.stock
       and old.description is not distinct from new.description
       and old.is_active is not distinct from new.is_active then
      return new;
    end if;

    v_old := jsonb_build_object(
      'name', old.name,
      'brand', old.brand,
      'price_kzt', old.price_kzt,
      'old_price_kzt', old.old_price_kzt,
      'stock', old.stock,
      'description', old.description,
      'is_active', old.is_active
    );
    v_new := jsonb_build_object(
      'name', new.name,
      'brand', new.brand,
      'price_kzt', new.price_kzt,
      'old_price_kzt', new.old_price_kzt,
      'stock', new.stock,
      'description', new.description,
      'is_active', new.is_active
    );
    insert into public.admin_audit_logs (actor_id, actor_email, action, entity_type, entity_id, entity_name, old_data, new_data)
    values (v_actor_id, v_actor_email, 'product_update', 'product', new.id::text, new.name, v_old, v_new);
    return new;
  elsif tg_op = 'DELETE' then
    v_old := jsonb_build_object(
      'name', old.name,
      'brand', old.brand,
      'price_kzt', old.price_kzt,
      'old_price_kzt', old.old_price_kzt,
      'stock', old.stock,
      'description', old.description,
      'is_active', old.is_active
    );
    insert into public.admin_audit_logs (actor_id, actor_email, action, entity_type, entity_id, entity_name, old_data, new_data)
    values (v_actor_id, v_actor_email, 'product_delete', 'product', old.id::text, old.name, v_old, null);
    return old;
  end if;
  return null;
end;
$$;

drop trigger if exists trg_audit_products on public.products;
create trigger trg_audit_products
  after insert or update or delete on public.products
  for each row execute procedure public.log_product_audit();

create or replace function public.log_order_status_audit()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_actor_id uuid := (select auth.uid());
  v_actor_email text := '';
begin
  if old.status is not distinct from new.status then
    return new;
  end if;

  if v_actor_id is not null then
    select coalesce(email, '') into v_actor_email from public.profiles where id = v_actor_id;
  else
    v_actor_email := 'system';
  end if;

  insert into public.admin_audit_logs (actor_id, actor_email, action, entity_type, entity_id, entity_name, old_data, new_data)
  values (
    v_actor_id,
    v_actor_email,
    'order_status_change',
    'order',
    new.id::text,
    new.order_number,
    jsonb_build_object('status', old.status),
    jsonb_build_object('status', new.status)
  );
  return new;
end;
$$;

drop trigger if exists trg_audit_orders_status on public.orders;
create trigger trg_audit_orders_status
  after update of status on public.orders
  for each row execute procedure public.log_order_status_audit();

create or replace function public.log_promo_audit()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_actor_id uuid := (select auth.uid());
  v_actor_email text := '';
begin
  if v_actor_id is not null then
    select coalesce(email, '') into v_actor_email from public.profiles where id = v_actor_id;
  else
    v_actor_email := 'system';
  end if;

  if tg_op = 'INSERT' then
    insert into public.admin_audit_logs (actor_id, actor_email, action, entity_type, entity_id, entity_name, old_data, new_data)
    values (
      v_actor_id,
      v_actor_email,
      'promo_create',
      'promo_code',
      new.id::text,
      new.code,
      null,
      jsonb_build_object('discount_type', new.discount_type, 'discount_value', new.discount_value, 'is_active', new.is_active)
    );
    return new;
  elsif tg_op = 'UPDATE' then
    if old.code is not distinct from new.code
       and old.discount_type is not distinct from new.discount_type
       and old.discount_value is not distinct from new.discount_value
       and old.min_order_kzt is not distinct from new.min_order_kzt
       and old.max_uses is not distinct from new.max_uses
       and old.max_uses_per_user is not distinct from new.max_uses_per_user
       and old.is_active is not distinct from new.is_active then
      return new;
    end if;

    insert into public.admin_audit_logs (actor_id, actor_email, action, entity_type, entity_id, entity_name, old_data, new_data)
    values (
      v_actor_id,
      v_actor_email,
      'promo_update',
      'promo_code',
      new.id::text,
      new.code,
      jsonb_build_object('discount_value', old.discount_value, 'is_active', old.is_active),
      jsonb_build_object('discount_value', new.discount_value, 'is_active', new.is_active)
    );
    return new;
  elsif tg_op = 'DELETE' then
    insert into public.admin_audit_logs (actor_id, actor_email, action, entity_type, entity_id, entity_name, old_data, new_data)
    values (
      v_actor_id,
      v_actor_email,
      'promo_delete',
      'promo_code',
      old.id::text,
      old.code,
      jsonb_build_object('discount_type', old.discount_type, 'discount_value', old.discount_value),
      null
    );
    return old;
  end if;
  return null;
end;
$$;

drop trigger if exists trg_audit_promo_codes on public.promo_codes;
create trigger trg_audit_promo_codes
  after insert or update or delete on public.promo_codes
  for each row execute procedure public.log_promo_audit();

revoke execute on function public.log_product_audit() from public, anon, authenticated;
revoke execute on function public.log_order_status_audit() from public, anon, authenticated;
revoke execute on function public.log_promo_audit() from public, anon, authenticated;

create or replace function public.restore_product_snapshot(p_audit_log_id uuid)
returns public.products
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_log public.admin_audit_logs;
  v_product public.products;
begin
  if not public.is_admin() then
    raise exception 'Доступ запрещён: требуются права администратора';
  end if;

  select * into v_log
  from public.admin_audit_logs
  where id = p_audit_log_id and entity_type = 'product' and old_data is not null;

  if not found then
    raise exception 'Запись истории или снимок товара не найдены';
  end if;

  update public.products
  set
    price_kzt = coalesce((v_log.old_data ->> 'price_kzt')::int, price_kzt),
    old_price_kzt = case
      when v_log.old_data ? 'old_price_kzt' and (v_log.old_data ->> 'old_price_kzt') is not null
        then (v_log.old_data ->> 'old_price_kzt')::int
      when v_log.old_data ? 'old_price_kzt' then null
      else old_price_kzt
    end,
    stock = coalesce((v_log.old_data ->> 'stock')::int, stock),
    description = coalesce(v_log.old_data ->> 'description', description),
    is_active = coalesce((v_log.old_data ->> 'is_active')::boolean, is_active),
    updated_at = now()
  where id = v_log.entity_id::uuid
  returning * into v_product;

  if not found then
    raise exception 'Товар уже удалён и не может быть восстановлен';
  end if;

  return v_product;
end;
$$;

revoke execute on function public.restore_product_snapshot(uuid) from public, anon;
grant execute on function public.restore_product_snapshot(uuid) to authenticated;

create or replace function public.bulk_adjust_stock(
  p_product_ids uuid[],
  p_delta integer
)
returns integer
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_count integer := 0;
begin
  if not public.is_admin() then
    raise exception 'Доступ запрещён: требуются права администратора';
  end if;

  update public.products
  set stock = greatest(0, stock + coalesce(p_delta, 0)),
      updated_at = now()
  where id = any(p_product_ids);

  get diagnostics v_count = row_count;
  return v_count;
end;
$$;

revoke execute on function public.bulk_adjust_stock(uuid[], integer) from public, anon;
grant execute on function public.bulk_adjust_stock(uuid[], integer) to authenticated;

-- 3. PERIOD-AWARE ADMIN ANALYTICS
drop function if exists public.get_admin_stats();

create or replace function public.get_admin_stats(p_days integer default null)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_result jsonb;
  v_cutoff timestamptz := case
    when p_days is not null and p_days > 0 then now() - make_interval(days => p_days)
    else null
  end;
begin
  if not public.is_admin() then
    raise exception 'Доступ запрещён: требуются права администратора';
  end if;

  select jsonb_build_object(
    'total_revenue_kzt', coalesce((
      select sum(total_kzt)
      from public.orders
      where status <> 'Отменён' and (v_cutoff is null or created_at >= v_cutoff)
    ), 0),
    'total_orders', (
      select count(*)
      from public.orders
      where v_cutoff is null or created_at >= v_cutoff
    ),
    'active_orders', (
      select count(*)
      from public.orders
      where status in ('Оформлен', 'В обработке', 'Отправлен')
        and (v_cutoff is null or created_at >= v_cutoff)
    ),
    'avg_order_kzt', coalesce((
      select round(avg(total_kzt))::bigint
      from public.orders
      where status <> 'Отменён' and (v_cutoff is null or created_at >= v_cutoff)
    ), 0),
    'total_products', (select count(*) from public.products where is_active = true),
    'low_stock_products', (select count(*) from public.products where is_active = true and stock <= 5),
    'total_users', (select count(*) from public.profiles),
    'top_products', coalesce((
      select jsonb_agg(t)
      from (
        select
          oi.product_name,
          sum(oi.quantity)::int as total_qty,
          sum(oi.price_at_purchase * oi.quantity)::bigint as total_revenue_kzt
        from public.order_items oi
        join public.orders o on o.id = oi.order_id
        where o.status <> 'Отменён' and (v_cutoff is null or o.created_at >= v_cutoff)
        group by oi.product_name
        order by total_qty desc, total_revenue_kzt desc
        limit 3
      ) t
    ), '[]'::jsonb)
  ) into v_result;

  return v_result;
end;
$$;

revoke execute on function public.get_admin_stats(integer) from public, anon;
grant execute on function public.get_admin_stats(integer) to authenticated;

-- 4. AI SERVER-SIDE RATE LIMIT LOGS
create table if not exists public.ai_request_logs (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  prompt_length integer not null default 0,
  created_at timestamptz not null default now()
);

create index if not exists idx_ai_request_logs_user_time on public.ai_request_logs(user_id, created_at desc);

alter table public.ai_request_logs enable row level security;

drop policy if exists "ai_request_logs_own_select" on public.ai_request_logs;
create policy "ai_request_logs_own_select" on public.ai_request_logs
  for select to authenticated
  using ((select auth.uid()) = user_id or (select public.is_admin()));

drop policy if exists "ai_request_logs_own_insert" on public.ai_request_logs;
create policy "ai_request_logs_own_insert" on public.ai_request_logs
  for insert to authenticated
  with check ((select auth.uid()) = user_id);

grant select, insert on public.ai_request_logs to authenticated;
