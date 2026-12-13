# Backend provider decision: Supabase

Status: recommended MVP choice; not yet provisioned or connected.

## Decision

Use **Supabase** for the first production backend:
- PostgreSQL for accounts, entitlements, usage metadata, grants, and audit records.
- Supabase Auth with Google as the initial sign-in provider.
- Row Level Security (RLS) for user-scoped data access.
- Edge Functions for privileged operations and provider calls.
- Supabase project secrets for server-only provider credentials.

This is a practical starting point for a small team because database, authentication, and server functions are managed together. It is not a promise of unlimited free usage; quotas and pricing must be checked against expected traffic before launch.

## Security boundaries

1. HAYPER AI uses a public/anon client key only. Never embed the service-role key in either APK.
2. HAYPER AI STUDIO has a separate OAuth client/audience. Admin status is read from a server-managed role table; an email address supplied by the app never grants admin access.
3. Enable RLS on every user-data table. Users may read only their own profile, subscription summary, usage summary, and tasks.
4. Only trusted Edge Functions may write subscription state, usage events, access grants, roles, and audit events.
5. Provider API keys stay in Edge Function secrets and are never returned to clients.
6. Keep private chat content out of Studio analytics by default; expose only operational metadata and aggregates.
7. Payments remain disabled until merchant/KYC setup and separate owner approval.

## Provisioning checklist

- [ ] Owner creates a Supabase project in the owner's own account and selects a region appropriate for the primary users.
- [ ] Save the project URL and public anon key; do not share the service-role key in chat or commit it to Git.
- [ ] Configure Google OAuth in Supabase Auth using the Google Web Client ID and authorized redirect URI.
- [ ] Configure Android OAuth clients and signing SHA fingerprints for both package IDs:
  - HAYPER AI: `com.wangzan101.mika`
  - HAYPER AI STUDIO: `com.hayperai.studio`
- [ ] Deploy database migrations and Edge Functions.
- [ ] Add server-side owner bootstrap through a one-time, private administrative procedure; do not self-assign the role from the app.
- [ ] Test RLS, token validation, admin separation, logout/revocation, rate limits, and audit logging.
- [ ] Add the project URL and public anon key to app build configuration only after the project exists. Keep all privileged keys server-side.

## Current status

No Supabase project has been created, no OAuth provider has been configured, and no backend URL or keys are available in this repository. Therefore Gmail login, live user records, Studio administration, and live usage metrics remain inactive. This document records the selected implementation direction only.

## Owner action needed

Create the Supabase project while signed into the owner's account. Then provide only the **Project URL** and **anon/public key** for client configuration. Never provide the service-role key, database password, Google client secret, or payment secrets in chat.


## Provisioned project status (2026-12-14)

- Supabase project **HAYPER AI** has been created in the owner's **Hayper ai** organization.
- Project reference: `hfosnbooorolxcufmxxm`.
- Region: `ap-south-1` (Mumbai).
- Project status at verification: `ACTIVE_HEALTHY`.
- Initial migration `initial_hayper_ai_schema` was applied successfully.
- Verified six public tables: `profiles`, `app_roles`, `subscriptions`, `access_grants`, `usage_events`, and `audit_events`; RLS is enabled on all six.
- Supabase security checks returned no warning-level findings at the time of verification.
- Project URL: `https://hfosnbooorolxcufmxxm.supabase.co`.
- Publishable/anon key exists in Supabase. It is intentionally not committed to Git.

Still pending: configure Google OAuth credentials, implement and deploy authenticated Edge Functions, bootstrap the verified owner role securely, configure app clients, and run end-to-end authorization tests. No user login is live yet.
