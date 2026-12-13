package com.wangzan101.mika.account

import java.net.URI

/**
 * Safe, non-secret configuration for account authentication.
 * The Supabase publishable key is designed for public clients; never add a service-role
 * key, SMTP password, or OAuth client secret to this configuration.
 */
data class AuthConfiguration(
    val backendBaseUrl: String = "",
    val googleWebClientId: String = "",
    val supabasePublishableKey: String = "",
) {
    val isReady: Boolean
        get() = hasSecureBackendUrl() && hasGoogleWebClientId()

    val emailOtpReady: Boolean
        get() = hasSecureBackendUrl() && supabasePublishableKey.startsWith("sb_publishable_")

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

object HayperAuthDefaults {
    // Publishable key is intentionally public and has no administrative privileges.
    // Do not place a service-role key or provider secret in the Android application.
    val configuration = AuthConfiguration(
        backendBaseUrl = "https://hfosnbooorolxcufmxxm.supabase.co",
        supabasePublishableKey = "sb_publishable_yWpDnLz7L8Dml5v6XvDqQQ_8zb9mC-Z",
    )

    val accountApiClient = HayperAccountApiClient(configuration.backendBaseUrl)
    val emailOtpClient = HayperEmailOtpClient(
        configuration.backendBaseUrl,
        configuration.supabasePublishableKey,
    )
}
