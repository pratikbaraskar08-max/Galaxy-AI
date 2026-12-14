-- Keep public client access least-privileged. Row-level policies further scope SELECT to the signed-in user's own rows.
BEGIN;
REVOKE ALL PRIVILEGES ON ALL TABLES IN SCHEMA public FROM anon, authenticated;
GRANT SELECT ON TABLE
  public.profiles,
  public.subscriptions,
  public.access_grants,
  public.usage_events
TO authenticated;
COMMIT;
