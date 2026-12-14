# HAYPER AI + Galaxy AI All-in-One Upgrade Plan

## Goal
Evolve this Android assistant into a modular all-in-one assistant while preserving the existing Mika/Galaxy AI capabilities and the user's working OpenRouter chat configuration.

This document is a roadmap, not a claim that every integration is already implemented.

## Language and interface policy
- Default app interface language is English: dashboard, navigation, settings, buttons, and system labels.
- Users may explicitly change the app interface language in Settings; remember their selection.
- AI chat, search prompts, translations, and generated content remain multilingual and should normally reply in the user's input language when the selected model supports it.
- Voice input/output language availability is provider-dependent and must be shown accurately.

## Product modules

1. **Unified AI Chat**
   - Keep the existing provider/model architecture and OpenRouter support.
   - Add a clear model picker, provider status, usage/cost visibility where provider APIs expose it, and graceful fallback/error messages.
   - Multilingual-first experience: let users chat in any language supported by the selected model/provider, detect the input language where supported, and respond in the same language by default.
   - Include major Indian languages (Hindi, Bengali, Telugu, Marathi, Tamil, Urdu, Gujarati, Kannada, Malayalam, Odia, Punjabi, Assamese, etc.) and major world languages (English, Spanish, French, Arabic, Chinese, Japanese, Korean, Portuguese, Russian, and others) in language selection where the provider supports them.
   - Add translation between supported languages, language preference controls, and clear fallback messaging when a model or speech provider does not support a requested language.
   - Voice Studio must show speech-to-text and text-to-speech language/voice availability separately; do not claim every language has equal voice quality or support.

2. **Voice Studio**
   - Speech-to-text input and text-to-speech output.
   - Configurable voice, language, playback speed, and hands-free conversation where supported.
   - Optional realtime voice providers only after explicit API configuration and permission.

3. **Vision and Image Studio**
   - Attach camera/gallery images and ask questions about them using a vision-capable model.
   - Image generation/editing through supported configured providers.
   - Clearly distinguish unavailable provider capability from a completed action.

4. **Web Search and Google connections**
   - Keep built-in web browsing/search.
   - Add optional, user-authorized Google OAuth integrations by service (Drive, Gmail, Calendar, Maps/YouTube where supported by official APIs).
   - Request minimum scopes, show connected-account status, and allow disconnect/revoke.
   - Never collect Google passwords or bypass Google's consent screens.

5. **Phone Assistant**
   - Preserve the existing Android phone-control flow and its system permission requirements.
   - Keep sensitive actions behind confirmation: calls, messages, purchases, account changes, deletion, and other irreversible actions.
   - Respect Android device-management policies; never bypass an administrator restriction.

6. **Code Studio and Files**
   - Preserve file tools and code execution where available.
   - Add clear file permissions, previews, and export/share controls.

7. **Video Studio**
   - Provide a module entry point and provider adapter design for text-to-video, image-to-video, editing, and effects.
   - Actual generation/editing requires compatible provider APIs, credentials, and often paid quotas; do not display a fake working state.

## Engineering requirements
- Inspect existing architecture before modifying production Kotlin/Compose code.
- Implement features in small, testable slices behind capability flags.
- Store API credentials using Android secure storage; never commit keys to Git.
- Keep Google OAuth tokens and provider credentials out of logs.
- Add unit/UI tests for settings, provider configuration, permissions, and error states.
- Preserve existing package/install behavior unless a deliberate migration is tested.
- Build a debug APK and run the available CI/unit tests after each implementation slice.

## Delivery phases
1. Audit current modules, model/provider interfaces, navigation, and build workflows.
2. Improve unified model selection and Hindi/Hinglish assistant experience without breaking OpenRouter.
3. Add voice and vision capability adapters and UI.
4. Add official Google OAuth integrations one service at a time.
5. Polish existing phone-control, files, web, and code workflows.
6. Add video provider adapters only after provider choice and credentials are available.
7. Run tests, build a new debug APK, and provide installation instructions.

## Acceptance criteria
- Existing OpenRouter chat still works after upgrade.
- Each module reports whether it is ready, needs permission, needs an API key, or is unavailable.
- No module claims success unless the underlying operation returns success.
- Sensitive actions require user confirmation and Android/Google system permissions.
