-- ============================================================================
-- Celia Perfume Store — Full Supabase Schema (PostgreSQL + RLS + RPC + Storage)
-- ============================================================================

create extension if not exists "pgcrypto";

-- ============================================================================
-- 0. БЕЗОПАСНОЕ СОЗДАНИЕ СХЕМЫ (БЕЗ УДАЛЕНИЯ СУЩЕСТВУЮЩИХ ТАБЛИЦ И ДАННЫХ)
-- Для поэтапных изменений используйте файлы в backend/migrations/.
-- ============================================================================

create sequence if not exists public.order_number_seq start with 10001;

-- ============================================================================
-- 1. ТАБЛИЦЫ
-- ============================================================================

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  email text,
  full_name text not null default '',
  city text not null default 'Almaty',
  role text not null default 'user' check (role in ('user', 'admin')),
  created_at timestamptz not null default now()
);

create table if not exists public.products (
  id uuid primary key default gen_random_uuid(),
  slug text unique,
  name text not null,
  brand text not null,
  gender text not null check (gender in ('Женские', 'Мужские', 'Унисекс')),
  category text not null default 'Женские',
  scent_family text not null,
  description text not null default '',
  description_kz text,
  description_en text,
  character_tags text[] not null default '{}',
  price_kzt integer not null check (price_kzt >= 0),
  old_price_kzt integer check (old_price_kzt is null or old_price_kzt >= 0),
  volume_ml integer not null default 50 check (volume_ml > 0),
  notes text[] not null default '{}',
  allergens text[] not null default '{}',
  longevity text not null default 'Средняя (5–7 ч)',
  season text not null default 'Всесезонный',
  intensity text not null default 'Средняя' check (intensity in ('Лёгкая', 'Средняя', 'Насыщенная')),
  is_premium boolean not null default false,
  is_new boolean not null default false,
  is_bestseller boolean not null default false,
  rating numeric(2,1) not null default 4.8 check (rating >= 0 and rating <= 5),
  stock integer not null default 15 check (stock >= 0),
  image_url text,
  local_drawable_name text,
  is_active boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.user_preferences (
  user_id uuid primary key references public.profiles(id) on delete cascade,
  favorite_gender text not null default 'Унисекс',
  favorite_families text[] not null default '{}',
  allergies text[] not null default '{}',
  max_budget_kzt integer not null default 45000 check (max_budget_kzt >= 0),
  intensity_result text not null default 'Сбалансированный шлейф',
  result_description text not null default '',
  quiz_completed boolean not null default false,
  updated_at timestamptz not null default now()
);

create table if not exists public.favorites (
  user_id uuid not null references public.profiles(id) on delete cascade,
  product_id uuid not null references public.products(id) on delete cascade,
  created_at timestamptz not null default now(),
  primary key (user_id, product_id)
);

create table if not exists public.cart_items (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  product_id uuid not null references public.products(id) on delete cascade,
  quantity integer not null default 1 check (quantity > 0),
  created_at timestamptz not null default now(),
  unique (user_id, product_id)
);

create table if not exists public.orders (
  id uuid primary key default gen_random_uuid(),
  order_number text not null unique,
  user_id uuid not null references public.profiles(id) on delete cascade,
  total_kzt integer not null check (total_kzt >= 0),
  status text not null default 'Оформлен' check (
    status in ('Оформлен', 'В обработке', 'Отправлен', 'Доставлен', 'Отменён')
  ),
  delivery_city text not null default 'Almaty',
  delivery_address text not null default 'Стандартная доставка',
  items_summary text not null default '',
  recipient_name text not null default '',
  recipient_phone text not null default '',
  delivery_method text not null default 'courier',
  payment_method text not null default 'kaspi',
  promo_code text,
  delivery_fee_kzt integer not null default 0,
  discount_kzt integer not null default 0,
  comment text not null default '',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.order_items (
  id uuid primary key default gen_random_uuid(),
  order_id uuid not null references public.orders(id) on delete cascade,
  product_id uuid references public.products(id) on delete set null,
  product_name text not null,
  price_at_purchase integer not null check (price_at_purchase >= 0),
  quantity integer not null check (quantity > 0)
);

create table if not exists public.reviews (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  author_name text not null,
  product_id uuid not null references public.products(id) on delete cascade,
  rating integer not null check (rating between 1 and 5),
  comment text not null default '',
  is_verified_purchase boolean not null default false,
  created_at timestamptz not null default now(),
  unique (user_id, product_id)
);

create table if not exists public.ai_chat_messages (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references public.profiles(id) on delete cascade,
  is_from_user boolean not null,
  message_text text not null,
  recommended_product_ids uuid[] not null default '{}',
  created_at timestamptz not null default now()
);

-- Восстанавливаем профили, если в auth.users уже есть пользователи
insert into public.profiles (id, email, full_name)
select
  u.id,
  u.email,
  coalesce(
    nullif(trim(u.raw_user_meta_data ->> 'full_name'), ''),
    initcap(split_part(coalesce(u.email, 'User'), '@', 1))
  )
from auth.users u
on conflict (id) do nothing;

insert into public.user_preferences (user_id)
select id from public.profiles
on conflict (user_id) do nothing;

-- Индексы для фильтрации и всех внешних ключей (FK)
create index if not exists idx_products_gender on public.products(gender);
create index if not exists idx_products_family on public.products(scent_family);
create index if not exists idx_favorites_product_id on public.favorites(product_id);
create index if not exists idx_cart_items_product_id on public.cart_items(product_id);
create index if not exists idx_orders_user_id on public.orders(user_id, created_at desc);
create index if not exists idx_order_items_order_id on public.order_items(order_id);
create index if not exists idx_order_items_product_id on public.order_items(product_id);
create index if not exists idx_reviews_product_id on public.reviews(product_id, created_at desc);
create index if not exists idx_ai_chat_user_id on public.ai_chat_messages(user_id, created_at asc);

-- Явные права доступа для Data API (создание заказов только через RPC checkout_cart)
grant usage on schema public to anon, authenticated;
grant select on public.products, public.reviews to anon, authenticated;
grant select, insert, update, delete on
  public.profiles,
  public.products,
  public.user_preferences,
  public.favorites,
  public.cart_items,
  public.reviews,
  public.ai_chat_messages
to authenticated;
grant select, update, delete on public.orders to authenticated;
grant select on public.order_items to authenticated;

-- ============================================================================
-- 2. ТРИГГЕРЫ И ВСПОМОГАТЕЛЬНЫЕ ФУНКЦИИ
-- ============================================================================

create or replace function public.current_user_role()
returns text
language sql
security definer
stable
set search_path = ''
as $$
  select role from public.profiles where id = (select auth.uid());
$$;

create or replace function public.is_admin()
returns boolean
language sql
security definer
stable
set search_path = ''
as $$
  select exists (
    select 1
    from public.profiles
    where id = (select auth.uid()) and role = 'admin'
  );
$$;

create or replace function public.handle_new_user()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_name text;
begin
  v_name := coalesce(
    nullif(trim(new.raw_user_meta_data ->> 'full_name'), ''),
    initcap(split_part(coalesce(new.email, 'User'), '@', 1))
  );

  insert into public.profiles (id, email, full_name)
  values (new.id, new.email, v_name)
  on conflict (id) do update
    set email = excluded.email,
        full_name = coalesce(nullif(public.profiles.full_name, ''), excluded.full_name);

  insert into public.user_preferences (user_id)
  values (new.id)
  on conflict (user_id) do nothing;

  return new;
end;
$$;

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
  after insert on auth.users
  for each row execute procedure public.handle_new_user();

create or replace function public.recalculate_product_rating()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_product_id uuid;
  v_avg numeric(2,1);
begin
  v_product_id := coalesce(new.product_id, old.product_id);

  select round(avg(rating)::numeric, 1)
  into v_avg
  from public.reviews
  where product_id = v_product_id;

  update public.products
  set rating = coalesce(v_avg, 4.8),
      updated_at = now()
  where id = v_product_id;

  return coalesce(new, old);
end;
$$;

drop trigger if exists trg_reviews_rating on public.reviews;
create trigger trg_reviews_rating
  after insert or update or delete on public.reviews
  for each row execute procedure public.recalculate_product_rating();

create or replace function public.set_review_verified_purchase()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  new.is_verified_purchase := exists (
    select 1
    from public.orders o
    join public.order_items oi on oi.order_id = o.id
    where o.user_id = new.user_id
      and oi.product_id = new.product_id
      and o.status <> 'Отменён'
  );
  return new;
end;
$$;

drop trigger if exists trg_reviews_verified_purchase on public.reviews;
create trigger trg_reviews_verified_purchase
  before insert or update on public.reviews
  for each row execute procedure public.set_review_verified_purchase();

create or replace function public.sync_stock_on_order_status_change()
returns trigger
language plpgsql
security definer
set search_path = ''
as $$
begin
  if old.status <> 'Отменён' and new.status = 'Отменён' then
    update public.products p
    set stock = p.stock + oi.quantity,
        updated_at = now()
    from public.order_items oi
    where oi.order_id = new.id and oi.product_id = p.id;
  elsif old.status = 'Отменён' and new.status <> 'Отменён' then
    update public.products p
    set stock = greatest(0, p.stock - oi.quantity),
        updated_at = now()
    from public.order_items oi
    where oi.order_id = new.id and oi.product_id = p.id;
  end if;
  return new;
end;
$$;

drop trigger if exists trg_orders_status_stock_sync on public.orders;
create trigger trg_orders_status_stock_sync
  after update of status on public.orders
  for each row execute procedure public.sync_stock_on_order_status_change();

-- ============================================================================
-- 3. БИЗНЕС-ЛОГИКА (RPC ФУНКЦИИ)
-- ============================================================================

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
  v_promo text := null;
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

  v_promo := nullif(upper(trim(coalesce(p_promo_code, ''))), '');
  if v_promo = 'CELIA10' then
    v_discount := round(v_subtotal * 0.10)::int;
  elsif v_promo = 'WELCOME' then
    v_discount := least(2000, v_subtotal);
  elsif v_promo = 'SATBAYEV' then
    v_discount := round(v_subtotal * 0.15)::int;
  else
    v_discount := 0;
    v_promo := null;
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
    v_promo,
    v_delivery_fee,
    v_discount,
    coalesce(trim(p_comment), '')
  )
  returning * into v_order;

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

create or replace function public.cancel_my_order(p_order_id uuid)
returns public.orders
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_user_id uuid := (select auth.uid());
  v_order public.orders;
begin
  if v_user_id is null then
    raise exception 'Необходима авторизация';
  end if;

  select * into v_order
  from public.orders
  where id = p_order_id and user_id = v_user_id;

  if not found then
    raise exception 'Заказ не найден';
  end if;

  if v_order.status not in ('Оформлен', 'В обработке') then
    raise exception 'Отменить можно только заказ в статусе «Оформлен» или «В обработке»';
  end if;

  update public.orders
  set status = 'Отменён',
      updated_at = now()
  where id = p_order_id
  returning * into v_order;

  return v_order;
end;
$$;

create or replace function public.get_admin_stats()
returns jsonb
language plpgsql
security definer
set search_path = ''
as $$
declare
  v_result jsonb;
begin
  if not public.is_admin() then
    raise exception 'Доступ запрещён: требуются права администратора';
  end if;

  select jsonb_build_object(
    'total_revenue_kzt', coalesce((select sum(total_kzt) from public.orders where status <> 'Отменён'), 0),
    'total_orders', (select count(*) from public.orders),
    'active_orders', (select count(*) from public.orders where status in ('Оформлен', 'В обработке', 'Отправлен')),
    'total_products', (select count(*) from public.products where is_active = true),
    'low_stock_products', (select count(*) from public.products where is_active = true and stock <= 3),
    'total_users', (select count(*) from public.profiles)
  ) into v_result;

  return v_result;
end;
$$;

revoke execute on function public.handle_new_user() from public, anon, authenticated;
revoke execute on function public.recalculate_product_rating() from public, anon, authenticated;
revoke execute on function public.set_review_verified_purchase() from public, anon, authenticated;
revoke execute on function public.sync_stock_on_order_status_change() from public, anon, authenticated;
revoke execute on function public.current_user_role() from public, anon;
grant execute on function public.current_user_role() to authenticated;
revoke execute on function public.is_admin() from public, anon;
grant execute on function public.is_admin() to authenticated;
revoke execute on function public.checkout_cart(text, text, text, text, text, text, text, text) from public, anon;
grant execute on function public.checkout_cart(text, text, text, text, text, text, text, text) to authenticated;
revoke execute on function public.cancel_my_order(uuid) from public, anon;
grant execute on function public.cancel_my_order(uuid) to authenticated;

revoke execute on function public.get_admin_stats() from public, anon;
grant execute on function public.get_admin_stats() to authenticated;

-- ============================================================================
-- 4. ROW LEVEL SECURITY (RLS)
-- ============================================================================

alter table public.profiles enable row level security;
alter table public.products enable row level security;
alter table public.user_preferences enable row level security;
alter table public.favorites enable row level security;
alter table public.cart_items enable row level security;
alter table public.orders enable row level security;
alter table public.order_items enable row level security;
alter table public.reviews enable row level security;
alter table public.ai_chat_messages enable row level security;

drop policy if exists "profiles_select_own_or_admin" on public.profiles;
create policy "profiles_select_own_or_admin" on public.profiles
  for select to authenticated
  using ((select auth.uid()) = id or (select public.is_admin()));

drop policy if exists "profiles_update_own" on public.profiles;
create policy "profiles_update_own" on public.profiles
  for update to authenticated
  using ((select auth.uid()) = id)
  with check (
    (select auth.uid()) = id
    and (role = (select public.current_user_role()) or (select public.is_admin()))
  );

drop policy if exists "products_select_anon" on public.products;
create policy "products_select_anon" on public.products
  for select to anon
  using (is_active = true);

drop policy if exists "products_select_authenticated" on public.products;
create policy "products_select_authenticated" on public.products
  for select to authenticated
  using (is_active = true or (select public.is_admin()));

drop policy if exists "products_admin_insert" on public.products;
create policy "products_admin_insert" on public.products
  for insert to authenticated
  with check ((select public.is_admin()));

drop policy if exists "products_admin_update" on public.products;
create policy "products_admin_update" on public.products
  for update to authenticated
  using ((select public.is_admin()))
  with check ((select public.is_admin()));

drop policy if exists "products_admin_delete" on public.products;
create policy "products_admin_delete" on public.products
  for delete to authenticated
  using ((select public.is_admin()));

drop policy if exists "prefs_own_all" on public.user_preferences;
create policy "prefs_own_all" on public.user_preferences
  for all to authenticated
  using ((select auth.uid()) = user_id or (select public.is_admin()))
  with check ((select auth.uid()) = user_id or (select public.is_admin()));

drop policy if exists "favorites_own_all" on public.favorites;
create policy "favorites_own_all" on public.favorites
  for all to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

drop policy if exists "cart_own_all" on public.cart_items;
create policy "cart_own_all" on public.cart_items
  for all to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

drop policy if exists "orders_select_own_or_admin" on public.orders;
create policy "orders_select_own_or_admin" on public.orders
  for select to authenticated
  using ((select auth.uid()) = user_id or (select public.is_admin()));

drop policy if exists "orders_insert_own" on public.orders;
drop policy if exists "orders_admin_update" on public.orders;
create policy "orders_admin_update" on public.orders
  for update to authenticated
  using ((select public.is_admin()))
  with check ((select public.is_admin()));

drop policy if exists "order_items_select_own_or_admin" on public.order_items;
create policy "order_items_select_own_or_admin" on public.order_items
  for select to authenticated
  using (
    (select public.is_admin()) or exists (
      select 1 from public.orders o
      where o.id = order_items.order_id and o.user_id = (select auth.uid())
    )
  );

drop policy if exists "order_items_insert_own" on public.order_items;

drop policy if exists "reviews_select_all" on public.reviews;
create policy "reviews_select_all" on public.reviews
  for select to anon, authenticated
  using (true);

drop policy if exists "reviews_insert_own" on public.reviews;
create policy "reviews_insert_own" on public.reviews
  for insert to authenticated
  with check ((select auth.uid()) = user_id);

drop policy if exists "reviews_update_own" on public.reviews;
create policy "reviews_update_own" on public.reviews
  for update to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

drop policy if exists "reviews_delete_own_or_admin" on public.reviews;
create policy "reviews_delete_own_or_admin" on public.reviews
  for delete to authenticated
  using ((select auth.uid()) = user_id or (select public.is_admin()));

drop policy if exists "ai_chat_own_all" on public.ai_chat_messages;
create policy "ai_chat_own_all" on public.ai_chat_messages
  for all to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

-- ============================================================================
-- 5. SUPABASE STORAGE (ХРАНИЛИЩЕ ФОТО ФЛАКОНОВ ДУХОВ)
-- ============================================================================

insert into storage.buckets (id, name, public)
values ('product-images', 'product-images', true)
on conflict (id) do nothing;

drop policy if exists "product_images_public_read" on storage.objects;
create policy "product_images_public_read" on storage.objects
  for select to anon, authenticated
  using (bucket_id = 'product-images');

drop policy if exists "product_images_admin_insert" on storage.objects;
create policy "product_images_admin_insert" on storage.objects
  for insert to authenticated
  with check (bucket_id = 'product-images' and (select public.is_admin()));

drop policy if exists "product_images_admin_update" on storage.objects;
create policy "product_images_admin_update" on storage.objects
  for update to authenticated
  using (bucket_id = 'product-images' and (select public.is_admin()))
  with check (bucket_id = 'product-images' and (select public.is_admin()));

drop policy if exists "product_images_admin_delete" on storage.objects;
create policy "product_images_admin_delete" on storage.objects
  for delete to authenticated
  using (bucket_id = 'product-images' and (select public.is_admin()));


-- ============================================================================
-- 6. ПРОМОКОДЫ, ЖУРНАЛ АУДИТА, РАСШИРЕННАЯ АНАЛИТИКА И ЛОГИ AI (MIGRATION 005)
-- ============================================================================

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


-- ============================================================================
-- 7. КОНТАКТНЫЕ ПОЛЯ ПРОФИЛЯ (MIGRATION 006)
-- ============================================================================

-- Migration 006: Add phone and default_address to profiles for checkout auto-fill

alter table public.profiles
  add column if not exists phone text not null default '',
  add column if not exists default_address text not null default '';


-- ============================================================================
-- 8. УСИЛЕНИЕ БЕЗОПАСНОСТИ, ИДЕМПОТЕНТНОСТИ И ЦЕЛОСТНОСТИ (MIGRATION 007)
-- ============================================================================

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

