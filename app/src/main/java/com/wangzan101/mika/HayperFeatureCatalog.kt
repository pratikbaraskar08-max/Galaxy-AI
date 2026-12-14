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
        HayperCapability(
            id = "universal_search",
            title = "Universal Search",
            description = "Find HAYPER AI tools, app sections, and connected web results from one search entry.",
            state = HayperCapabilityState.PLANNED,
            requirement = "In-app destination registry plus a configured web search provider for live website results.",
        ),
        HayperCapability(
            id = "news_search",
            title = "News Search",
            description = "Search current news and open original publisher sources.",
            state = HayperCapabilityState.REQUIRES_PROVIDER,
            requirement = "A supported news or web search provider and network access.",
        ),
        HayperCapability(
            id = "image_search",
            title = "Image Search",
            description = "Find images on the web and open their source pages.",
            state = HayperCapabilityState.REQUIRES_PROVIDER,
            requirement = "A supported image search provider and source-link handling.",
        ),
        HayperCapability(
            id = "video_search",
            title = "Video Search",
            description = "Find videos and open their original hosting pages.",
            state = HayperCapabilityState.REQUIRES_PROVIDER,
            requirement = "A supported video search provider and network access.",
        ),
        HayperCapability(
            id = "maps_places",
            title = "Maps and Places",
            description = "Search places, businesses, and directions through an eligible maps service.",
            state = HayperCapabilityState.REQUIRES_PROVIDER,
            requirement = "Maps provider credentials, location permission when needed, and applicable billing.",
        ),
        HayperCapability(
            id = "voice_studio",
            title = "Voice Studio",
            description = "Create speech from text and manage supported voice options.",
            state = HayperCapabilityState.REQUIRES_PROVIDER,
            requirement = "An installed Android TTS engine or a licensed speech provider; voice cloning needs separate consent and provider support.",
        ),
        HayperCapability(
            id = "social_media_manager",
            title = "Social Media Manager",
            description = "Prepare content and manage connected social accounts with user approval.",
            state = HayperCapabilityState.PLANNED,
            requirement = "Official platform OAuth, approved API access, and per-action user authorization.",
        ),
        HayperCapability(
            id = "admin_dashboard",
            title = "Admin Dashboard",
            description = "View app configuration, connected services, and operational status.",
            state = HayperCapabilityState.PLANNED,
            requirement = "An authenticated admin role and secure backend data model.",
        ),
        HayperCapability(
            id = "cloud_workspace",
            title = "Cloud Workspace",
            description = "Create and manage remote projects, files, and development tasks.",
            state = HayperCapabilityState.PLANNED,
            requirement = "A secure cloud execution service, account authentication, and resource limits.",
        ),
        HayperCapability(
            id = "agent_automation",
            title = "Agent Automation",
            description = "Plan multi-step tasks and operate supported apps or websites after approval.",
            state = HayperCapabilityState.REQUIRES_PERMISSION,
            requirement = "Supported automation tools, user-granted permissions, and confirmation for sensitive actions.",
        ),
        HayperCapability(
            id = "multilingual",
            title = "Multilingual Assistant",
            description = "Understand and respond in languages supported by the selected model and voice provider.",
            state = HayperCapabilityState.REQUIRES_PROVIDER,
            requirement = "A multilingual AI model; speech languages additionally depend on the installed or connected voice engine.",
        ),
        HayperCapability(
            id = "text_to_video",
            title = "Text to Video",
            description = "Generate video clips from text prompts.",
            state = HayperCapabilityState.PLANNED,
            requirement = "A compatible video-generation provider, media storage, and usage billing.",
        ),
        HayperCapability(
            id = "image_to_video",
            title = "Image to Video",
            description = "Animate user-selected images into video clips.",
            state = HayperCapabilityState.PLANNED,
            requirement = "A compatible image-to-video model and media-processing pipeline.",
        ),
    )

    fun find(id: String): HayperCapability? = capabilities.firstOrNull { it.id == id }

    fun inState(state: HayperCapabilityState): List<HayperCapability> =
        capabilities.filter { it.state == state }
}
