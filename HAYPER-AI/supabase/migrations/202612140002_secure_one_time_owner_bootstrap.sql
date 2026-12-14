create or replace function public.bootstrap_hayper_owner(p_user_id uuid)
returns void
language plpgsql
security definer
set search_path = ''
as $$
begin
  perform pg_catalog.pg_advisory_xact_lock(pg_catalog.hashtextextended('hayper-ai-owner-bootstrap-v1', 0));
  if p_user_id is null or not exists (select 1 from auth.users where id = p_user_id) then
    raise exception 'verified_auth_user_required';
  end if;
  if exists (select 1 from public.app_roles) then
    raise exception 'owner_bootstrap_already_used';
  end if;
  insert into public.app_roles (user_id, role, created_at)
  values (p_user_id, 'owner', pg_catalog.now());
  insert into public.audit_events (
    id, actor_user_id, action, target_user_id, outcome, reason, metadata, created_at
  ) values (
    pg_catalog.gen_random_uuid(), p_user_id, 'owner_bootstrap', p_user_id, 'success',
    'First owner assigned through verified one-time bootstrap',
    '{"source":"secure_owner_bootstrap"}'::jsonb, pg_catalog.now()
  );
end;
$$;
revoke all on function public.bootstrap_hayper_owner(uuid) from public;
revoke all on function public.bootstrap_hayper_owner(uuid) from anon;
revoke all on function public.bootstrap_hayper_owner(uuid) from authenticated;
grant execute on function public.bootstrap_hayper_owner(uuid) to service_role;
