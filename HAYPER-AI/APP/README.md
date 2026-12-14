# HAYPER AI — Public App

This folder is reserved for the normal-user application. It is intentionally separate from ADMIN.

## User journey

1. App launch → branded welcome/sign-in screen.
2. Sign in using secure email authentication and/or official Google OAuth after OAuth credentials are configured.
3. Authenticated users land on the HAYPER AI dashboard.
4. Dashboard navigation: Home, AI Chat, Web Search, Code Studio, Cloud/Google Workspace, Video Studio, Image Studio, Voice Studio, My Files, Settings, Plans and Help.
5. Account settings include profile, connected providers, privacy, data export/delete, language, notifications and subscription state.

## Feature modules

- AI Chat: provider abstraction, streaming, conversation history, attachments and tool permissions.
- Web Search: source-backed research with citations and user-controlled browsing.
- Code Studio: editor, safe execution sandbox, project/file handling and logs.
- Cloud/Google: explicit Google OAuth scopes, Drive/Gmail/Calendar integrations only after user consent; separate provider adapters.
- Video Studio: upload/import, timeline editing, captions, transitions, effects and provider-backed generation.
- Image Studio: image generation, editing, uploads and export.
- Voice Studio: multilingual TTS, voice catalog, audio generation, consent-verified cloning and deletion workflow.
- My Files: private per-user storage with access rules.
- Plans: Free and Pro entitlement checks enforced by backend.

## Readiness

This folder is the clean implementation boundary and specification. No feature is considered live until its provider, credentials, backend, tests and end-to-end behavior are in place.
