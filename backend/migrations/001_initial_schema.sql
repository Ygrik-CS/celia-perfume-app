-- Migration 001: Initial schema for Celia Perfume Store (non-destructive)
create extension if not exists "pgcrypto";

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

create index if not exists idx_products_gender on public.products(gender);
create index if not exists idx_products_family on public.products(scent_family);
create index if not exists idx_favorites_product_id on public.favorites(product_id);
create index if not exists idx_cart_items_product_id on public.cart_items(product_id);
create index if not exists idx_orders_user_id on public.orders(user_id, created_at desc);
create index if not exists idx_order_items_order_id on public.order_items(order_id);
create index if not exists idx_order_items_product_id on public.order_items(product_id);
create index if not exists idx_reviews_product_id on public.reviews(product_id, created_at desc);
create index if not exists idx_ai_chat_user_id on public.ai_chat_messages(user_id, created_at asc);

alter table public.profiles enable row level security;
alter table public.products enable row level security;
alter table public.user_preferences enable row level security;
alter table public.favorites enable row level security;
alter table public.cart_items enable row level security;
alter table public.orders enable row level security;
alter table public.order_items enable row level security;
alter table public.reviews enable row level security;
alter table public.ai_chat_messages enable row level security;
