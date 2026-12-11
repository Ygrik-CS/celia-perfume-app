# База данных и серверная логика Celia Perfume Store (Supabase)

Весь клиентский код Android-приложения (UI, ViewModel, работа с БД и вызов серверного ИИ) реализован на **100% Kotlin** (`app/`).
В этой папке хранятся SQL-скрипты и поэтапные неразрушающие миграции **Supabase PostgreSQL**:

- `backend/schema.sql` — полный снимок схемы для **чистой установки** (`IF NOT EXISTS`, без `DROP TABLE CASCADE`). Файл генерируется после применения миграций и вручную не редактируется.
- `backend/migrations/` — последовательные миграции (`001`–`007`) для безопасного развития БД без потери данных. Подробная таблица — в [`backend/migrations/README.md`](migrations/README.md).
  - `001_initial_schema.sql` — основные таблицы и индексы;
  - `002_harden_grants_and_rls.sql` — разделение политик для `anon`/`authenticated` и возврат остатков при отмене;
  - `003_checkout_and_multilang.sql` — расширенные поля заказа и переводы товаров (`KZ`/`EN`);
  - `004_security_order_seq_and_verified_reviews.sql` — запрет прямой вставки заказов, `order_number_seq`, `reviews.is_verified_purchase`;
  - `005_promo_codes_audit_and_analytics.sql` — таблицы промокодов (`promo_codes`, `promo_code_usages`), журнал аудита админа (`admin_audit_logs` + триггеры + откат снимка `restore_product_snapshot`), массовое изменение остатков (`bulk_adjust_stock`), аналитика по периодам (`get_admin_stats(p_days)`) и лимит запросов к ИИ (`ai_request_logs`);
  - `006_profile_contact_fields.sql` — сохранение телефона и адреса доставки по умолчанию в `profiles`;
  - `007_backend_hardening.sql` — серверный справочник городов `delivery_cities`, идемпотентность заказов (`idempotency_key`), защита от deadlock в `checkout_cart`, откат промокода и бейджа проверенной покупки при отмене заказа, атомарный rate-limit `check_and_log_ai_request`, пагинированная RPC `get_admin_orders_page`, минимальные SQL-гранты и `CHECK`-ограничения.
- `backend/seed.sql` — первичное наполнение каталога (20 ароматов).

## Разделение окружений (Dev / Prod)
Для безопасной разработки и демонстрации рекомендуется использовать отдельные проекты Supabase:
1. **Dev-проект** (`SUPABASE_URL` / `SUPABASE_ANON_KEY` в локальном `local.properties` и debug-сборке): для тестирования новых миграций `backend/migrations/*.sql`.
2. **Prod-проект** (в `local.properties` или CI/CD при `assembleRelease`): накатываются только проверенные миграции по порядку (`001` → `007`) без пересоздания таблиц.

## Правила работы со схемой
1. **Существующая БД** — только новые миграции по порядку номеров. Уже применённые миграции задним числом не редактируются.
2. **Чистая БД** — `schema.sql`, затем `seed.sql`; миграции в этом случае не нужны.
3. **Least privilege (с миграции 007)** — на `public` действует `revoke all` и явные `grant`. Каждая новая таблица или клиентская операция (`insert` / `update` / `upsert` / `delete`) требует явного гранта в той же миграции. `upsert` в PostgreSQL — это `INSERT ... ON CONFLICT DO UPDATE`, поэтому для него нужны и `insert`, и `update` (либо `ignoreDuplicates = true` на клиенте).

## Безопасный ИИ-прокси (`celia-ai` Edge Function v4)
- Gemini API-ключ **не хранится в Android APK / BuildConfig**.
- Вызовы **Celia AI** идут через серверную Supabase Edge Function `celia-ai` (`verify_jwt = true`), которая:
  1. Проверяет JWT через `supabase.auth.getUser()` (`401` без токена);
  2. Ограничивает длину запроса (`<= 600` символов) и применяет атомарный fail-closed rate-limit через RPC `check_and_log_ai_request` (`25` запросов/час на пользователя и `1500`/сутки глобально, иначе `429`);
  3. Загружает актуальный каталог и аллергены напрямую из PostgreSQL (`products`, `user_preferences`), игнорируя клиентские списки;
  4. Работает с проверенными моделями Gemini 2.5 в рамках общего таймаута `18 сек`, скрывает внутренние ошибки за безопасными кодами и дедуплицирует `recommended_product_ids` по реальным UUID из БД.
