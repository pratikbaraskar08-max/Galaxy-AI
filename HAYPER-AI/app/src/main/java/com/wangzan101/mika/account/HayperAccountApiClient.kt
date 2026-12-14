package com.wangzan101.mika.account

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException

data class HayperAccountProfile(
    val id: String,
    val displayName: String?,
    val planLabel: String,
    val createdAt: String?,
)

data class HayperAccountIdentity(
    val id: String,
    val email: String?,
    val emailVerified: Boolean,
)

data class HayperAccountMe(
    val user: HayperAccountIdentity,
    val profile: HayperAccountProfile?,
)

/**
 * Calls the authenticated account-me Edge Function.
 *
 * The caller supplies a short-lived Supabase access token at request time. Never pass
 * a service-role key, Google Client Secret, or other server credential to this class.
 */
class HayperAccountApiClient(
    backendBaseUrl: String,
    private val httpClient: OkHttpClient = OkHttpClient(),
) {
    private val endpoint = backendBaseUrl.toHttpUrl().newBuilder()
        .addPathSegments("functions/v1/account-me")
        .build()

    suspend fun getMyAccount(accessToken: String): HayperAccountMe = withContext(Dispatchers.IO) {
        require(accessToken.isNotBlank()) { "A signed-in user's access token is required." }

        val request = Request.Builder()
            .url(endpoint)
            .header("Authorization", "Bearer $accessToken")
            .header("Accept", "application/json")
            .get()
            .build()

        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IOException("Account request failed with HTTP ${response.code}.")
            }
            if (body.isBlank()) throw IOException("Account service returned an empty response.")

            val root = JSONObject(body)
            val userJson = root.optJSONObject("user")
                ?: throw IOException("Account service response is missing user data.")
            val profileJson = root.optJSONObject("profile")

            HayperAccountMe(
                user = HayperAccountIdentity(
                    id = userJson.getString("id"),
                    email = userJson.optString("email").takeUnless { it == "null" || it.isBlank() },
                    emailVerified = userJson.optBoolean("email_verified", false),
                ),
                profile = profileJson?.let {
                    HayperAccountProfile(
                        id = it.getString("id"),
                        displayName = it.optString("display_name").takeUnless { value -> value == "null" || value.isBlank() },
                        planLabel = it.optString("plan_label", "Free"),
                        createdAt = it.optString("created_at").takeUnless { value -> value == "null" || value.isBlank() },
                    )
                },
            )
        }
    }
}
