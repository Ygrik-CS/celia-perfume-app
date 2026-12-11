-- Migration 004: Block direct client INSERT on orders/order_items, use order_number_seq, and verify review purchases

drop policy if exists "orders_insert_own" on public.orders;
drop policy if exists "order_items_insert_own" on public.order_items;
revoke insert on public.orders, public.order_items from authenticated;

create sequence if not exists public.order_number_seq start with 10001;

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

revoke execute on function public.checkout_cart(text, text, text, text, text, text, text, text) from public, anon;
grant execute on function public.checkout_cart(text, text, text, text, text, text, text, text) to authenticated;

alter table public.reviews
  add column if not exists is_verified_purchase boolean not null default false;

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

revoke execute on function public.set_review_verified_purchase() from public, anon, authenticated;

update public.reviews r
set is_verified_purchase = exists (
  select 1
  from public.orders o
  join public.order_items oi on oi.order_id = o.id
  where o.user_id = r.user_id
    and oi.product_id = r.product_id
    and o.status <> 'Отменён'
);
