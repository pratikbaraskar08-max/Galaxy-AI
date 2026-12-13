package com.wangzan101.mika.account

import java.net.URI

/**
 * Safe, non-secret configuration gate for account authentication.
 *
 * Values are intentionally empty until a real HTTPS backend and Google Web Client ID
 * are provisioned. Never place an OAuth client secret or service-account key in the app.
 */
data class AuthConfiguration(
    val backendBaseUrl: String = "",
    val googleWebClientId: String = "",
) {
    val isReady: Boolean
        get() = hasSecureBackendUrl() && hasGoogleWebClientId()

    fun missingRequirements(): List<String> = buildList {
        if (!hasSecureBackendUrl()) add("A deployed HTTPS authentication backend is required.")
        if (!hasGoogleWebClientId()) add("A Google OAuth Web Client ID is required.")
    }

    private fun hasSecureBackendUrl(): Boolean = runCatching {
        val uri = URI(backendBaseUrl)
        uri.scheme.equals("https", ignoreCase = true) &&
            !uri.host.isNullOrBlank() &&
            uri.userInfo == null
    }.getOrDefault(false)

    private fun hasGoogleWebClientId(): Boolean =
        googleWebClientId.endsWith(".apps.googleusercontent.com") &&
            googleWebClientId.substringBefore(".apps.googleusercontent.com").isNotBlank() &&
            !googleWebClientId.any { it.isWhitespace() }
}

/**
 * Default configuration keeps authentication disabled. A future backend integration
 * must inject real public configuration and still validate Google ID tokens server-side.
 */
object HayperAuthDefaults {
    // Public project URL only; the Google OAuth client ID is supplied after setup.
    // No service-role key or provider secret belongs in the Android application.
    val configuration = AuthConfiguration(
        backendBaseUrl = "https://hfosnbooorolxcufmxxm.supabase.co",
    )

    val accountApiClient = HayperAccountApiClient(configuration.backendBaseUrl)
}
