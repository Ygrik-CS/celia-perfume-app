-- Migration 006: Add phone and default_address to profiles for checkout auto-fill

alter table public.profiles
  add column if not exists phone text not null default '',
  add column if not exists default_address text not null default '';
