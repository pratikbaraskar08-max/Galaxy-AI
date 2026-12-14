package ai.hayper.app.data

data class FeatureDestination(
    val id: String,
    val title: String,
    val description: String
)

object FeatureCatalog {
    val all: List<FeatureDestination> = listOf(
        FeatureDestination("ai-chat", "AI Chat", "Ask, write, reason and plan"),
        FeatureDestination("ai-agent", "AI Agent", "Plan multi-step tasks and use connected tools with your approval"),
        FeatureDestination("web-search", "Web Search", "Research with cited sources"),
        FeatureDestination("code-studio", "Code Studio", "Build and debug projects"),
        FeatureDestination("cloud-google", "Cloud & Google", "Connect Google services with consent"),
        FeatureDestination("video-studio", "Video Studio", "Edit and generate videos"),
        FeatureDestination("image-studio", "Image Studio", "Generate and edit images"),
        FeatureDestination("voice-studio", "Voice Studio", "Text-to-speech and voice tools"),
        FeatureDestination("my-files", "My Files", "Your private uploads and creations"),
        FeatureDestination("settings", "Settings", "Account, privacy and providers")
    )

    fun find(id: String): FeatureDestination? = all.firstOrNull { it.id == id }
}
