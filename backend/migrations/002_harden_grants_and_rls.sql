-- Migration 002: Harden function execute grants, split product anon/authenticated policies, and sync stock on order cancel

revoke execute on function public.handle_new_user() from public, anon, authenticated;
revoke execute on function public.recalculate_product_rating() from public, anon, authenticated;
revoke execute on function public.current_user_role() from public, anon;
grant execute on function public.current_user_role() to authenticated;
revoke execute on function public.is_admin() from public, anon;
grant execute on function public.is_admin() to authenticated;
revoke execute on function public.get_admin_stats() from public, anon;
grant execute on function public.get_admin_stats() to authenticated;

drop policy if exists "products_select_all" on public.products;
drop policy if exists "products_select_anon" on public.products;
create policy "products_select_anon" on public.products
  for select to anon
  using (is_active = true);

drop policy if exists "products_select_authenticated" on public.products;
create policy "products_select_authenticated" on public.products
  for select to authenticated
  using (is_active = true or (select public.is_admin()));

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

revoke execute on function public.sync_stock_on_order_status_change() from public, anon, authenticated;
