create or replace function public.bootstrap_hayper_owner(p_user_id uuid)
returns void
language plpgsql
security definer
set search_path = ''
as $function$
declare
  v_allowed boolean;
begin
  perform pg_catalog.pg_advisory_xact_lock(pg_catalog.hashtextextended('hayper-ai-owner-bootstrap-v1', 0));

  select exists (
    select 1
    from auth.users u
    where u.id = p_user_id
      and u.email_confirmed_at is not null
      and pg_catalog.lower(pg_catalog.btrim(u.email)) = 'pratikbaraskar072@gmail.com'
  ) into v_allowed;

  if p_user_id is null or not v_allowed then
    raise exception 'owner_email_not_allowlisted_or_unverified';
  end if;

  if exists (select 1 from public.app_roles) then
    raise exception 'owner_bootstrap_already_used';
  end if;

  insert into public.app_roles (user_id, role, created_at)
  values (p_user_id, 'owner', pg_catalog.now());

  insert into public.audit_events (
    id, actor_user_id, action, target_user_id, outcome, reason, metadata, created_at
  ) values (
    pg_catalog.gen_random_uuid(),
    p_user_id,
    'owner_bootstrap',
    p_user_id,
    'success',
    'First owner assigned to the verified allowlisted email through one-time bootstrap',
    '{"source":"secure_owner_bootstrap","email_allowlist":true}'::jsonb,
    pg_catalog.now()
  );
end;
$function$;

revoke all on function public.bootstrap_hayper_owner(uuid) from public, anon, authenticated;
grant execute on function public.bootstrap_hayper_owner(uuid) to service_role;
