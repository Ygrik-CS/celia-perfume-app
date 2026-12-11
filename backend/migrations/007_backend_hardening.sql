-- ============================================================================
-- Migration 007: Backend Hardening
-- 1. Server-side delivery_cities table (source of truth for cities & fees)
-- 2. Idempotency key + deadlock-safe ORDER BY + is_active check in checkout_cart
-- 3. Strict promo validation in checkout_cart + promo refund on order cancel
-- 4. Verified purchase badge recalculation on order cancel/restore
-- 5. Atomic AI rate limiting RPC (per-user hourly + global daily + TTL cleanup)
-- 6. Paginated admin orders RPC with server-side profile JOIN
-- 7. Missing FK indexes + CHECK length/invariant constraints
-- 8. Principle of least privilege (revoke TRUNCATE/TRIGGER/excess grants & rls_auto_enable)
-- ============================================================================

-- 1. Справочник городов и тарифов доставки (единый источник правды на сервере)
create table if not exists public.delivery_cities (
  canonical_name text primary key,
  name_kz text not null,
  name_en text not null,
  is_popular boolean not null default false,
  has_courier boolean not null default false,
  has_pickup boolean not null default false,
  has_kz_post boolean not null default false,
  courier_fee_kzt integer not null default 1500 check (courier_fee_kzt >= 0),
  free_courier_threshold_kzt integer not null default 30000 check (free_courier_threshold_kzt >= 0),
  kz_post_fee_kzt integer not null default 2000 check (kz_post_fee_kzt >= 0)
);

alter table public.delivery_cities enable row level security;

drop policy if exists "delivery_cities_select_all" on public.delivery_cities;
create policy "delivery_cities_select_all"
  on public.delivery_cities for select
  to anon, authenticated
  using (true);

drop policy if exists "delivery_cities_admin_write" on public.delivery_cities;
drop policy if exists "delivery_cities_admin_insert" on public.delivery_cities;
create policy "delivery_cities_admin_insert"
  on public.delivery_cities for insert
  to authenticated
  with check ((select public.is_admin()));

drop policy if exists "delivery_cities_admin_update" on public.delivery_cities;
create policy "delivery_cities_admin_update"
  on public.delivery_cities for update
  to authenticated
  using ((select public.is_admin()))
  with check ((select public.is_admin()));

drop policy if exists "delivery_cities_admin_delete" on public.delivery_cities;
create policy "delivery_cities_admin_delete"
  on public.delivery_cities for delete
  to authenticated
  using ((select public.is_admin()));

insert into public.delivery_cities (
  canonical_name, name_kz, name_en, is_popular, has_courier, has_pickup, has_kz_post
) values
  ('Алматы', 'Алматы', 'Almaty', true, true, true, true),
  ('Астана', 'Астана', 'Astana', true, true, false, true),
  ('Шымкент', 'Шымкент', 'Shymkent', true, true, false, true),
  ('Актау', 'Ақтау', 'Aktau', false, false, false, true),
  ('Актобе', 'Ақтөбе', 'Aktobe', false, true, false, true),
  ('Атырау', 'Атырау', 'Atyrau', false, false, false, true),
  ('Жезказган', 'Жезқазған', 'Zhezkazgan', false, false, false, false),
  ('Караганда', 'Қарағанды', 'Karaganda', false, true, false, true),
  ('Кокшетау', 'Көкшетау', 'Kokshetau', false, false, false, true),
  ('Костанай', 'Қостанай', 'Kostanay', false, false, false, true),
  ('Кызылорда', 'Қызылорда', 'Kyzylorda', false, false, false, true),
  ('Павлодар', 'Павлодар', 'Pavlodar', false, false, false, true),
  ('Петропавловск', 'Петропавл', 'Petropavl', false, false, false, true),
  ('Семей', 'Семей', 'Semey', false, false, false, true),
  ('Талдыкорган', 'Талдықорған', 'Taldykorgan', false, false, false, true),
  ('Тараз', 'Тараз', 'Taraz', false, false, false, true),
  ('Туркестан', 'Түркістан', 'Turkistan', false, false, false, true),
  ('Уральск', 'Орал', 'Oral', false, false, false, true),
  ('Усть-Каменогорск', 'Өскемен', 'Oskemen', false, false, false, true),
  ('Экибастуз', 'Екібастұз', 'Ekibastuz', false, false, false, false)
on conflict (canonical_name) do update set
  name_kz = excluded.name_kz,
  name_en = excluded.name_en,
  is_popular = excluded.is_popular,
  has_courier = excluded.has_courier,
  has_pickup = excluded.has_pickup,
  has_kz_post = excluded.has_kz_post;

-- 2. Идемпотентность заказов
alter table public.orders
  add column if not exists idempotency_key uuid;

create unique index if not exists idx_orders_user_idempotency_key
  on public.orders(user_id, idempotency_key)
  where idempotency_key is not null;

-- 3. Недостающие индексы (Supabase Performance Advisor)
create index if not exists idx_admin_audit_logs_actor_id
  on public.admin_audit_logs(actor_id);

create index if not exists idx_promo_code_usages_user_id
  on public.promo_code_usages(user_id);

create index if not exists idx_ai_request_logs_created_at
  on public.ai_request_logs(created_at desc);

-- 4. CHECK-ограничения длины и бизнес-инвариантов
do $$
begin
  if not exists (select 1 from pg_constraint where conname = 'chk_orders_lengths') then
    alter table public.orders
      add constraint chk_orders_lengths check (
        char_length(coalesce(comment, '')) <= 500
        and char_length(coalesce(delivery_address, '')) <= 300
        and char_length(coalesce(recipient_name, '')) <= 120
        and char_length(coalesce(recipient_phone, '')) <= 40
      );
  end if;

  if not exists (select 1 from pg_constraint where conname = 'chk_orders_enums_and_fees') then
    alter table public.orders
      add constraint chk_orders_enums_and_fees check (
        status in ('Оформлен', 'В обработке', 'Отправлен', 'Доставлен', 'Отменён')
        and delivery_method in ('courier', 'pickup', 'kz_post')
        and payment_method in ('kaspi', 'card', 'cash')
        and delivery_fee_kzt >= 0
        and discount_kzt >= 0
      );
  end if;

  if not exists (select 1 from pg_constraint where conname = 'chk_reviews_lengths') then
    alter table public.reviews
      add constraint chk_reviews_lengths check (
        char_length(coalesce(comment, '')) <= 1500
        and char_length(coalesce(author_name, '')) <= 120
      );
  end if;

  if not exists (select 1 from pg_constraint where conname = 'chk_ai_chat_message_length') then
    alter table public.ai_chat_messages
      add constraint chk_ai_chat_message_length check (
        char_length(coalesce(message_text, '')) <= 4000
      );
  end if;

  if not exists (select 1 from pg_constraint where conname = 'chk_profiles_lengths') then
    alter table public.profiles
      add constraint chk_profiles_lengths check (
        char_length(coalesce(full_name, '')) <= 120
        and char_length(coalesce(phone, '')) <= 40
        and char_length(coalesce(default_address, '')) <= 300
      );
  end if;

  if not exists (select 1 from pg_constraint where conname = 'chk_products_old_price') then
    alter table public.products
      add constraint chk_products_old_price check (
        old_price_kzt is null or old_price_kzt >= price_kzt
      );
  end if;
end $$;

-- 5. Усиленная RPC checkout_cart:
--    - идемпотентность по (user_id, p_idempotency_key) + advisory lock
--    - ORDER BY p.id перед FOR UPDATE OF p (защита от deadlock 40P01)
--    - проверка p.is_active = true
--    - серверная валидация города и способа доставки по public.delivery_cities
--    - строгая ошибка при невалидном/просроченном промокоде (никакого тихого сброса скидки)
drop function if exists public.checkout_cart(text, text, text, text, text, text, text, text);

create or replace function public.checkout_cart(
  p_delivery_city text default 'Алматы',
  p_delivery_address text default 'Стандартная доставка',
  p_recipient_name text default '',
  p_recipient_phone text default '',
  p_delivery_method text default 'courier',
  p_payment_method text default 'kaspi',
  p_promo_code text default null,
  p_comment text default '',
  p_idempotency_key uuid default null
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
  v_city_input text;
  v_city_rec public.delivery_cities;
  v_order public.orders;
  v_item record;
begin
  if v_user_id is null then
    raise exception 'Необходима авторизация для оформления заказа';
  end if;

  perform pg_advisory_xact_lock(hashtext('checkout:' || v_user_id::text));

  if p_idempotency_key is not null then
    select * into v_order
    from public.orders
    where user_id = v_user_id and idempotency_key = p_idempotency_key;

    if found then
      return v_order;
    end if;
  end if;

  if char_length(coalesce(p_delivery_address, '')) > 300 then
    raise exception 'Адрес доставки слишком длинный (максимум 300 символов)';
  end if;
  if char_length(coalesce(p_recipient_name, '')) > 120 then
    raise exception 'Имя получателя слишком длинное (максимум 120 символов)';
  end if;
  if char_length(coalesce(p_recipient_phone, '')) > 40 then
    raise exception 'Номер телефона слишком длинный';
  end if;
  if char_length(coalesce(p_comment, '')) > 500 then
    raise exception 'Комментарий к заказу слишком длинный (максимум 500 символов)';
  end if;

  v_city_input := coalesce(nullif(trim(p_delivery_city), ''), 'Алматы');
  select * into v_city_rec
  from public.delivery_cities
  where lower(canonical_name) = lower(v_city_input)
     or lower(name_kz) = lower(v_city_input)
     or lower(name_en) = lower(v_city_input)
  limit 1;

  if not found or not (v_city_rec.has_courier or v_city_rec.has_pickup or v_city_rec.has_kz_post) then
    raise exception 'Доставка в город "%" временно недоступна', v_city_input;
  end if;

  v_method := coalesce(nullif(trim(p_delivery_method), ''), 'courier');
  if v_method not in ('courier', 'pickup', 'kz_post') then
    raise exception 'Некорректный способ доставки: %', v_method;
  end if;

  if (v_method = 'courier' and not v_city_rec.has_courier)
     or (v_method = 'pickup' and not v_city_rec.has_pickup)
     or (v_method = 'kz_post' and not v_city_rec.has_kz_post) then
    raise exception 'Способ доставки "%" недоступен для города %', v_method, v_city_rec.canonical_name;
  end if;

  v_payment := coalesce(nullif(trim(p_payment_method), ''), 'kaspi');
  if v_payment not in ('kaspi', 'card', 'cash') then
    raise exception 'Некорректный способ оплаты: %', v_payment;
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
      p.stock,
      p.is_active
    from public.cart_items c
    join public.products p on p.id = c.product_id
    where c.user_id = v_user_id
    order by p.id asc
    for update of p
  loop
    if not v_item.is_active then
      raise exception 'Товар "%" больше недоступен для продажи', v_item.product_name;
    end if;

    if v_item.stock < v_item.quantity then
      raise exception 'Недостаточно товара "%" на складе (доступно: %)', v_item.product_name, v_item.stock;
    end if;

    v_subtotal := v_subtotal + (v_item.price_kzt * v_item.quantity);
    if v_summary <> '' then
      v_summary := v_summary || ', ';
    end if;
    v_summary := v_summary || v_item.product_name || ' × ' || v_item.quantity;
  end loop;

  v_delivery_fee := case
    when v_method = 'pickup' then 0
    when v_method = 'kz_post' then v_city_rec.kz_post_fee_kzt
    else case when v_subtotal >= v_city_rec.free_courier_threshold_kzt then 0 else v_city_rec.courier_fee_kzt end
  end;

  v_promo_code := nullif(upper(trim(coalesce(p_promo_code, ''))), '');
  if v_promo_code is not null then
    select * into v_promo_rec
    from public.promo_codes
    where upper(code) = v_promo_code and is_active = true
    for update;

    if not found then
      raise exception 'Промокод "%" не найден или отключён', v_promo_code;
    end if;

    if v_promo_rec.expires_at is not null and v_promo_rec.expires_at < now() then
      raise exception 'Срок действия промокода "%" истёк', v_promo_rec.code;
    end if;

    if v_subtotal < v_promo_rec.min_order_kzt then
      raise exception 'Минимальная сумма заказа для промокода "%": % ТГ', v_promo_rec.code, v_promo_rec.min_order_kzt;
    end if;

    if v_promo_rec.max_uses is not null and v_promo_rec.used_count >= v_promo_rec.max_uses then
      raise exception 'Лимит использований промокода "%" исчерпан', v_promo_rec.code;
    end if;

    select count(*) into v_user_uses
    from public.promo_code_usages
    where promo_code_id = v_promo_rec.id and user_id = v_user_id;

    if v_user_uses >= v_promo_rec.max_uses_per_user then
      raise exception 'Вы уже использовали промокод "%"', v_promo_rec.code;
    end if;

    if v_promo_rec.discount_type = 'percent' then
      v_discount := round(v_subtotal * (least(100, v_promo_rec.discount_value) / 100.0))::int;
    else
      v_discount := least(v_promo_rec.discount_value, v_subtotal);
    end if;
    v_promo_code := v_promo_rec.code;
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
    comment,
    idempotency_key
  )
  values (
    'ORD-' || lpad(nextval('public.order_number_seq')::text, 5, '0'),
    v_user_id,
    v_final_total,
    'Оформлен',
    v_city_rec.canonical_name,
    coalesce(nullif(trim(p_delivery_address), ''), 'Стандартная доставка'),
    v_summary,
    coalesce(trim(p_recipient_name), ''),
    coalesce(trim(p_recipient_phone), ''),
    v_method,
    v_payment,
    v_promo_code,
    v_delivery_fee,
    v_discount,
    coalesce(trim(p_comment), ''),
    p_idempotency_key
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

-- 6. Триггер смены статуса заказа: возврат склада + откат промокода + пересчёт is_verified_purchase
create or replace function public.sync_stock_on_order_status_change()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_usage record;
begin
  if old.status <> 'Отменён' and new.status = 'Отменён' then
    update public.products p
    set stock = p.stock + oi.quantity,
        updated_at = now()
    from public.order_items oi
    where oi.order_id = new.id and oi.product_id = p.id;

    for v_usage in
      delete from public.promo_code_usages
      where order_id = new.id
      returning promo_code_id
    loop
      update public.promo_codes
      set used_count = greatest(0, used_count - 1),
          updated_at = now()
      where id = v_usage.promo_code_id;
    end loop;

    update public.reviews r
    set is_verified_purchase = exists (
      select 1
      from public.orders o
      join public.order_items oi2 on oi2.order_id = o.id
      where o.user_id = r.user_id
        and oi2.product_id = r.product_id
        and o.status <> 'Отменён'
    )
    where r.user_id = new.user_id
      and r.product_id in (
        select oi.product_id from public.order_items oi where oi.order_id = new.id
      );

  elsif old.status = 'Отменён' and new.status <> 'Отменён' then
    update public.products p
    set stock = greatest(0, p.stock - oi.quantity),
        updated_at = now()
    from public.order_items oi
    where oi.order_id = new.id and oi.product_id = p.id;

    update public.reviews r
    set is_verified_purchase = true
    where r.user_id = new.user_id
      and r.product_id in (
        select oi.product_id from public.order_items oi where oi.order_id = new.id
      );
  end if;

  return new;
end;
$$;

-- 7. Атомарный rate-limit для Celia AI (per-user hourly + global daily + TTL cleanup)
drop policy if exists "ai_request_logs_insert_own" on public.ai_request_logs;

create or replace function public.check_and_log_ai_request(
  p_prompt_length integer,
  p_user_hourly_limit integer default 25,
  p_global_daily_limit integer default 1500
)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_user_id uuid := (select auth.uid());
  v_user_count integer := 0;
  v_global_count integer := 0;
begin
  if v_user_id is null then
    raise exception 'Необходима авторизация';
  end if;

  perform pg_advisory_xact_lock(hashtext('ai_rl:' || v_user_id::text));

  select count(*) into v_user_count
  from public.ai_request_logs
  where user_id = v_user_id
    and created_at >= now() - interval '1 hour';

  if v_user_count >= p_user_hourly_limit then
    return jsonb_build_object(
      'allowed', false,
      'reason', 'user_rate_limit',
      'retry_after_sec', 3600
    );
  end if;

  select count(*) into v_global_count
  from public.ai_request_logs
  where created_at >= now() - interval '24 hours';

  if v_global_count >= p_global_daily_limit then
    return jsonb_build_object(
      'allowed', false,
      'reason', 'global_daily_limit',
      'retry_after_sec', 3600
    );
  end if;

  insert into public.ai_request_logs (user_id, prompt_length)
  values (v_user_id, greatest(0, least(coalesce(p_prompt_length, 0), 5000)));

  if random() < 0.05 then
    delete from public.ai_request_logs
    where created_at < now() - interval '30 days';
  end if;

  return jsonb_build_object(
    'allowed', true,
    'remaining_hour', greatest(0, p_user_hourly_limit - v_user_count - 1)
  );
end;
$$;

create or replace function public.cleanup_old_ai_request_logs(p_keep_days integer default 30)
returns integer
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_deleted integer := 0;
begin
  if not public.is_admin() then
    raise exception 'Доступ запрещён';
  end if;

  delete from public.ai_request_logs
  where created_at < now() - make_interval(days => greatest(1, coalesce(p_keep_days, 30)));
  get diagnostics v_deleted = row_count;
  return v_deleted;
end;
$$;

-- 8. Пагинированная выгрузка заказов для админ-панели с серверным JOIN профилей
create or replace function public.get_admin_orders_page(
  p_limit integer default 50,
  p_offset integer default 0,
  p_status text default null
)
returns jsonb
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_limit integer := greatest(1, least(coalesce(p_limit, 50), 200));
  v_offset integer := greatest(0, coalesce(p_offset, 0));
  v_status text := nullif(trim(coalesce(p_status, '')), '');
  v_result jsonb;
begin
  if not public.is_admin() then
    raise exception 'Доступ запрещён: требуются права администратора';
  end if;

  select coalesce(jsonb_agg(row_obj), '[]'::jsonb)
  into v_result
  from (
    select jsonb_build_object(
      'id', o.id,
      'order_number', o.order_number,
      'user_id', o.user_id,
      'total_kzt', o.total_kzt,
      'status', o.status,
      'delivery_city', o.delivery_city,
      'delivery_address', o.delivery_address,
      'items_summary', o.items_summary,
      'recipient_name', o.recipient_name,
      'recipient_phone', o.recipient_phone,
      'delivery_method', o.delivery_method,
      'payment_method', o.payment_method,
      'promo_code', o.promo_code,
      'delivery_fee_kzt', o.delivery_fee_kzt,
      'discount_kzt', o.discount_kzt,
      'comment', o.comment,
      'created_at', o.created_at,
      'customer_name', coalesce(pr.full_name, ''),
      'customer_email', coalesce(pr.email, '')
    ) as row_obj
    from public.orders o
    left join public.profiles pr on pr.id = o.user_id
    where v_status is null or o.status = v_status
    order by o.created_at desc
    limit v_limit
    offset v_offset
  ) sub;

  return v_result;
end;
$$;

-- 9. Принцип минимальных привилегий (убираем TRUNCATE, TRIGGER, REFERENCES и лишние права)
revoke all on all tables in schema public from anon, authenticated;

grant select on public.products, public.reviews, public.delivery_cities to anon;

grant select, insert, update, delete on public.products to authenticated;
grant select, insert, update, delete on public.delivery_cities to authenticated;
grant select, insert, update on public.profiles to authenticated;
grant select, insert, update on public.user_preferences to authenticated;
grant select, insert, delete on public.favorites to authenticated;
grant select, insert, update, delete on public.cart_items to authenticated;
grant select, update on public.orders to authenticated;
grant select on public.order_items to authenticated;
grant select, insert, update, delete on public.reviews to authenticated;
grant select, insert, delete on public.ai_chat_messages to authenticated;
grant select, insert, update, delete on public.promo_codes to authenticated;
grant select on public.promo_code_usages to authenticated;
grant select on public.admin_audit_logs to authenticated;
grant select on public.ai_request_logs to authenticated;

do $$
begin
  if exists (
    select 1 from pg_proc p
    join pg_namespace n on n.oid = p.pronamespace
    where n.nspname = 'public' and p.proname = 'rls_auto_enable'
  ) then
    execute 'revoke execute on function public.rls_auto_enable() from public, anon, authenticated';
  end if;
end $$;

revoke execute on function public.sync_stock_on_order_status_change() from public, anon, authenticated;

revoke execute on function public.checkout_cart(text, text, text, text, text, text, text, text, uuid) from public, anon;
grant execute on function public.checkout_cart(text, text, text, text, text, text, text, text, uuid) to authenticated;

revoke execute on function public.check_and_log_ai_request(integer, integer, integer) from public, anon;
grant execute on function public.check_and_log_ai_request(integer, integer, integer) to authenticated;

revoke execute on function public.cleanup_old_ai_request_logs(integer) from public, anon;
grant execute on function public.cleanup_old_ai_request_logs(integer) to authenticated;

revoke execute on function public.get_admin_orders_page(integer, integer, text) from public, anon;
grant execute on function public.get_admin_orders_page(integer, integer, text) to authenticated;
