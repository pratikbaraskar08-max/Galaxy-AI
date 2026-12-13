package com.wangzan101.mika

/**
 * HAYPER AI capability map.
 *
 * This is a product-facing inventory, not a claim that every provider/API is configured.
 * A capability becomes available only when its native implementation and required
 * user-granted permissions/provider credentials are present.
 */
enum class HayperCapabilityState {
    AVAILABLE,
    REQUIRES_PROVIDER,
    REQUIRES_PERMISSION,
    PLANNED,
}

data class HayperCapability(
    val id: String,
    val title: String,
    val description: String,
    val state: HayperCapabilityState,
    val requirement: String? = null,
)

object HayperFeatureCatalog {
    const val PRODUCT_NAME = "HAYPER AI"

    val capabilities: List<HayperCapability> = listOf(
        HayperCapability(
            id = "ai_chat",
            title = "AI Chat",
            description = "Chat with configured AI providers and switch models.",
            state = HayperCapabilityState.AVAILABLE,
            requirement = "At least one provider must be configured.",
        ),
        HayperCapability(
            id = "web_search",
            title = "Web Search",
            description = "Research information from the web with source links.",
            state = HayperCapabilityState.REQUIRES_PROVIDER,
            requirement = "A supported search integration and network access.",
        ),
        HayperCapability(
            id = "voice_input",
            title = "Voice Input",
            description = "Speak prompts using Android speech recognition.",
            state = HayperCapabilityState.REQUIRES_PERMISSION,
            requirement = "Microphone permission and a speech recognition service.",
        ),
        HayperCapability(
            id = "voice_output",
            title = "Voice Output",
            description = "Read assistant responses aloud.",
            state = HayperCapabilityState.REQUIRES_PERMISSION,
            requirement = "An installed Android text-to-speech engine or configured voice provider.",
        ),
        HayperCapability(
            id = "phone_assistant",
            title = "Phone Assistant",
            description = "Perform supported device actions with explicit Android permissions.",
            state = HayperCapabilityState.REQUIRES_PERMISSION,
            requirement = "Supported Android version, user approval, and device-policy access.",
        ),
        HayperCapability(
            id = "google_services",
            title = "Google Services",
            description = "Connect eligible Google services through official sign-in and APIs.",
            state = HayperCapabilityState.REQUIRES_PROVIDER,
            requirement = "Google OAuth consent and the relevant enabled APIs.",
        ),
        HayperCapability(
            id = "image_studio",
            title = "Image Studio",
            description = "Generate or edit images through a supported image model.",
            state = HayperCapabilityState.REQUIRES_PROVIDER,
            requirement = "A compatible image-generation provider; usage may be billed.",
        ),
        HayperCapability(
            id = "video_studio",
            title = "Video Studio",
            description = "Create and edit video using compatible generation or editing services.",
            state = HayperCapabilityState.PLANNED,
            requirement = "A compatible video provider and media-processing implementation.",
        ),
        HayperCapability(
            id = "code_studio",
            title = "Code Studio",
            description = "Use configured coding-capable models for development tasks.",
            state = HayperCapabilityState.REQUIRES_PROVIDER,
            requirement = "A coding-capable model and optional sandbox permissions.",
        ),
        HayperCapability(
            id = "google_drive",
            title = "Google Drive",
            description = "Access user-selected Drive files through the official API.",
            state = HayperCapabilityState.PLANNED,
            requirement = "Google OAuth scopes and Drive API integration.",
        ),
    )

    fun find(id: String): HayperCapability? = capabilities.firstOrNull { it.id == id }

    fun inState(state: HayperCapabilityState): List<HayperCapability> =
        capabilities.filter { it.state == state }
}
