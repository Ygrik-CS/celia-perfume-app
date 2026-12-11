# Celia — Perfume Store

**Celia** — мобильный интернет-магазин парфюмерии для Android с ИИ-сомелье, умным подбором ароматов по характеру и аллергенам, полноценной корзиной, оформлением заказов и админ-панелью.

Курсовая работа по дисциплине **«Разработка мобильных приложений»**, Satbayev University.

<p align="left">
  <img src="app/src/main/res/drawable/celia_logo_rose.jpg" width="220" alt="Celia Parfumerie">
</p>

---

## О приложении

Celia — это не просто витрина каталога. Приложение закрывает полный путь покупателя:

- знакомство с брендом и подбор аромата;
- поиск и фильтрация каталога;
- учёт личных аллергенов и предпочтений;
- избранное и корзина;
- оформление заказа с доставкой, оплатой и промокодом;
- история и отмена заказов;
- отзывы с бейджем «проверенная покупка»;
- админ-панель с аналитикой, товарами, заказами, промокодами и журналом действий;
- ИИ-сомелье **Celia AI**, который подбирает ароматы по описанию характера, повода или бюджета.

Интерфейс локализован на **русский, казахский и английский** языки, поддерживает **светлую и тёмную тему**.

## Скриншоты

> Файлы скриншотов лежат в [`docs/screenshots/`](docs/screenshots/). Список имён — в [`docs/screenshots/README.md`](docs/screenshots/README.md).

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01-splash.png" width="240"><br><sub>Splash</sub></td>
    <td align="center"><img src="docs/screenshots/02-auth.png" width="240"><br><sub>Вход и регистрация</sub></td>
    <td align="center"><img src="docs/screenshots/03-home.png" width="240"><br><sub>Главная</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/04-catalog.png" width="240"><br><sub>Каталог и категории</sub></td>
    <td align="center"><img src="docs/screenshots/09-favorites.png" width="240"><br><sub>Избранное</sub></td>
    <td align="center"><img src="docs/screenshots/10-profile.png" width="240"><br><sub>Профиль</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/12-settings.png" width="240"><br><sub>Настройки</sub></td>
    <td align="center"><img src="docs/screenshots/13-about.png" width="240"><br><sub>О приложении</sub></td>
    <td align="center"><img src="docs/screenshots/14-admin-dashboard.png" width="240"><br><sub>Админ: аналитика</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/15-admin-products.png" width="240"><br><sub>Админ: товары</sub></td>
    <td align="center"><img src="docs/screenshots/16-admin-orders.png" width="240"><br><sub>Админ: заказы</sub></td>
    <td align="center"><img src="docs/screenshots/17-admin-promos.png" width="240"><br><sub>Админ: промокоды</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/18-admin-audit.png" width="240"><br><sub>Админ: журнал действий</sub></td>
    <td align="center"><img src="docs/screenshots/19-admin-reviews.png" width="240"><br><sub>Админ: отзывы</sub></td>
    <td></td>
  </tr>
</table>

## Возможности

### Каталог и подбор
- каталог с категориями, скидками и хитами продаж;
- поиск по названию, бренду, нотам и тегам характера;
- фильтры по бюджету, полу, семейству ароматов и сезону;
- учёт личных аллергенов пользователя;
- подборки «на каждый день», «в подарок», «на вечер», «свежее»;
- карточка аромата с нотами, стойкостью, интенсивностью и отзывами.

### Покупки
- избранное с мгновенным сохранением;
- корзина с контролем остатков;
- оформление заказа: город, адрес, способ получения, оплата, комментарий;
- промокоды с серверной валидацией;
- идемпотентность оформления заказа;
- история заказов и отмена в допустимых статусах;
- отзывы и рейтинг с пересчётом на стороне БД.

### Celia AI
- подбор ароматов по свободному описанию запроса;
- анализ характера получателя подарка, бюджета и аллергенов;
- ответы на RU / KZ / EN;
- серверный прокси через Supabase Edge Function, без API-ключей в APK;
- офлайн-резерв с локальным подбором при недоступности сервера.

### Админ-панель
- выручка, число заказов, средний чек, клиенты;
- аналитика за выбранный период;
- управление товарами: создание, редактирование, остатки, фото в Storage;
- управление заказами и статусами;
- промокоды: создание, включение/отключение, лимиты;
- журнал действий администратора с возможностью откатить изменение товара;
- модерация отзывов.

## Технологии

| Слой | Решение |
|---|---|
| Язык | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Навигация | Navigation Compose |
| Состояние | AndroidViewModel, StateFlow/Compose State, Coroutines |
| Сеть | Ktor Client (OkHttp), kotlinx.serialization |
| Backend | Supabase: Auth, PostgreSQL, Row Level Security, RPC, Storage |
| Серверная логика | Supabase Edge Function (Deno) + Google Gemini API |
| Изображения | Coil |
| Сборка | Gradle Kotlin DSL, AGP, R8 |

### Архитектура

```
app/src/main/java/com/celia/perfumeshop/
├── data/                 # доменные модели и справочники
│   └── remote/           # Supabase-клиент, DTO, репозиторий, AI-сервис
├── navigation/           # маршруты и граф навигации
├── ui/
│   ├── screens/          # экраны Compose
│   ├── theme/            # палитра, типографика, строки RU/KZ/EN
│   └── viewmodel/        # состояние приложения и бизнес-операции
└── MainActivity.kt
```

## Backend

В папке [`backend/`](backend/) хранятся SQL-скрипты и миграции Supabase:

- `schema.sql` — полный снимок схемы для чистой установки;
- `migrations/001–007` — последовательные неразрушающие миграции;
- `seed.sql` — наполнение каталога;
- `diagnostics/check_privileges.sql` — аудит прав и RLS.

Ключевые решения:

- **RLS** на всех таблицах: пользователь видит только свои данные, админ — через роль `profiles.role`;
- **RPC**: `checkout_cart`, `cancel_my_order`, `get_admin_stats`, `get_admin_orders_page`, `validate_promo_code`, `check_and_log_ai_request`;
- **least privilege**: явные `GRANT` для `anon` / `authenticated` после миграции 007;
- **аудит**: журнал действий администратора и откат снимка товара;
- **лимиты AI**: 25 запросов/час на пользователя и 1500/сутки глобально;
- **JWT-проверка** Edge Function: запросы без токена отклоняются.


## Сборка

### Требования
- Android Studio (JBR / JDK 17+);
- Android SDK с compileSdk 37;
- проект Supabase с применёнными `backend/schema.sql` и `backend/seed.sql`.

### Конфигурация

В корне проекта создайте `local.properties`:

```properties
sdk.dir=C:\\Users\\<user>\\AppData\\Local\\Android\\Sdk
SUPABASE_URL=https://<project>.supabase.co
SUPABASE_ANON_KEY=<anon-key>
```

Файл `local.properties` в `.gitignore` и в репозиторий не попадает.

### Debug

```bash
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

### Release

Для подписи используется `keystore.properties` (не коммитится):

```properties
storeFile=celia-release.jks
storePassword=...
keyAlias=celia-release
keyPassword=...
```

```bash
./gradlew assembleRelease
```

APK: `app/build/outputs/apk/release/app-release.apk`. Готовый установочный файл публикуется в разделе **Releases**.

## Установка

1. Скачайте APK из [Releases](../../releases/latest).
2. Разрешите установку из неизвестных источников.
3. Установите и войдите или зарегистрируйтесь.

> Приложение использует внешний Supabase-проект, поэтому для полноценной работы нужен интернет.

## Версия

- `versionName`: **1.1**
- `versionCode`: **2**
- `minSdk`: 26, `targetSdk`: 37

## Авторы

- **Измайлова Нурсулу**
- **Исламберді Алижан**

Satbayev University · «Разработка мобильных приложений»

---

<p align="center"><sub>Celia — Perfume Store · 2026</sub></p>
