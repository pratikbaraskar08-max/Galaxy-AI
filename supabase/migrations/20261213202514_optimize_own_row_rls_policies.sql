-- Avoid per-row re-evaluation of auth.uid() in owner-scoped SELECT policies.
-- This is a performance-only change; row visibility and write permissions are unchanged.
alter policy "grant read own" on public.access_grants
    using (user_id = (select auth.uid()));

alter policy "profile read own" on public.profiles
    using (id = (select auth.uid()));

alter policy "subscription read own" on public.subscriptions
    using (user_id = (select auth.uid()));

alter policy "usage read own" on public.usage_events
    using (user_id = (select auth.uid()));
