-- ============================================================================
-- Celia Perfume Store — аудит прав Data API (RLS + GRANT)
-- Запускать в Supabase SQL Editor. Только чтение, ничего не меняет.
-- ============================================================================

-- 1. Права authenticated по таблицам.
-- После миграции 007 действует least-privilege: у каждой таблицы должен быть
-- ровно тот набор прав, который нужен клиенту (и не больше).
select
  table_name,
  string_agg(privilege_type, ', ' order by privilege_type) as privileges
from information_schema.role_table_grants
where table_schema = 'public'
  and grantee = 'authenticated'
group by table_name
order by table_name;

-- 2. Ожидаемые операции клиента (см. CeliaRepository.kt).
--   profiles          select, update
--   products          select, insert, update, delete
--   user_preferences  select, insert, update   (upsert => insert + update)
--   favorites         select, insert, delete   (upsert c ignoreDuplicates)
--   cart_items        select, insert, update, delete
--   orders            select, update
--   order_items       select
--   reviews           select, insert, update, delete
--   ai_chat_messages  select, insert, delete
--   promo_codes       select, insert, update, delete
--   promo_code_usages select
--   admin_audit_logs  select
--   ai_request_logs   select
--   delivery_cities   select, insert, update, delete

-- 3. Таблицы с включённым RLS. Для публичных таблиц RLS обязателен.
select
  c.relname as table_name,
  c.relrowsecurity as rls_enabled,
  c.relforcerowsecurity as rls_forced
from pg_class c
join pg_namespace n on n.oid = c.relnamespace
where n.nspname = 'public'
  and c.relkind = 'r'
order by c.relname;

-- 4. Политики RLS по таблицам (для проверки, что доступ ограничен владельцем/админом).
select
  schemaname,
  tablename,
  policyname,
  cmd,
  roles
from pg_policies
where schemaname = 'public'
order by tablename, policyname;
