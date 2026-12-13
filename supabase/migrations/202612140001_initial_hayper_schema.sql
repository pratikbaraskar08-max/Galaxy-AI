-- HAYPER AI initial Supabase schema.
-- Apply only after creating a Supabase project and reviewing this migration.
-- Privileged writes are intentionally reserved for trusted server functions/service role.

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  display_name text,
  plan_label text not null default 'Free' check (plan_label in ('Free', 'Pro', 'Admin')),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.app_roles (
  user_id uuid primary key references auth.users(id) on delete cascade,
  role text not null check (role in ('owner', 'admin', 'support')),
  created_at timestamptz not null default now()
);

create table if not exists public.subscriptions (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  plan_code text not null check (plan_code in ('free', 'pro_monthly', 'pro_annual', 'complimentary')),
  status text not null check (status in ('active', 'inactive', 'pending', 'cancelled', 'expired')),
  starts_at timestamptz,
  ends_at timestamptz,
  provider_reference text,
  created_at timestamptz not null default now()
);

create table if not exists public.access_grants (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  granted_by uuid not null references auth.users(id),
  scope jsonb not null default '["pro"]'::jsonb,
  starts_at timestamptz not null default now(),
  ends_at timestamptz,
  revoked_at timestamptz,
  reason text,
  created_at timestamptz not null default now()
);

create table if not exists public.usage_events (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  feature_code text not null,
  provider_code text,
  model_code text,
  quantity numeric(14,4) not null default 1,
  estimated_cost_inr numeric(14,4),
  status text not null check (status in ('queued', 'succeeded', 'failed', 'cancelled')),
  created_at timestamptz not null default now()
);

create table if not exists public.audit_events (
  id uuid primary key default gen_random_uuid(),
  actor_user_id uuid references auth.users(id),
  action text not null,
  target_user_id uuid references auth.users(id),
  outcome text not null,
  reason text,
  metadata jsonb not null default '{}'::jsonb,
  created_at timestamptz not null default now()
);

create index if not exists subscriptions_user_created_idx on public.subscriptions(user_id, created_at desc);
create index if not exists grants_user_active_idx on public.access_grants(user_id, starts_at, ends_at) where revoked_at is null;
create index if not exists usage_user_created_idx on public.usage_events(user_id, created_at desc);
create index if not exists audit_created_idx on public.audit_events(created_at desc);

alter table public.profiles enable row level security;
alter table public.app_roles enable row level security;
alter table public.subscriptions enable row level security;
alter table public.access_grants enable row level security;
alter table public.usage_events enable row level security;
alter table public.audit_events enable row level security;

drop policy if exists "profile read own" on public.profiles;
create policy "profile read own" on public.profiles for select to authenticated
  using (id = auth.uid());

drop policy if exists "profile update own basic" on public.profiles;
create policy "profile update own basic" on public.profiles for update to authenticated
  using (id = auth.uid()) with check (id = auth.uid());

drop policy if exists "subscription read own" on public.subscriptions;
create policy "subscription read own" on public.subscriptions for select to authenticated
  using (user_id = auth.uid());

drop policy if exists "grant read own" on public.access_grants;
create policy "grant read own" on public.access_grants for select to authenticated
  using (user_id = auth.uid());

drop policy if exists "usage read own" on public.usage_events;
create policy "usage read own" on public.usage_events for select to authenticated
  using (user_id = auth.uid());

-- No client policies for app_roles or audit_events. Privileged operations
-- must go through a server-side Edge Function that verifies admin role and audits.
