-- Migration 003: Extended checkout fields, cancel_my_order RPC, and multilingual product descriptions (KZ/EN)

alter table public.orders
  add column if not exists recipient_name text not null default '',
  add column if not exists recipient_phone text not null default '',
  add column if not exists delivery_method text not null default 'courier',
  add column if not exists payment_method text not null default 'kaspi',
  add column if not exists promo_code text,
  add column if not exists delivery_fee_kzt integer not null default 0,
  add column if not exists discount_kzt integer not null default 0,
  add column if not exists comment text not null default '';

drop function if exists public.checkout_cart(text, text);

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

revoke execute on function public.cancel_my_order(uuid) from public, anon;
grant execute on function public.cancel_my_order(uuid) to authenticated;

alter table public.products
  add column if not exists description_kz text,
  add column if not exists description_en text;
