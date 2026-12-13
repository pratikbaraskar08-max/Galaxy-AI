package com.wangzan101.mika.account

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.net.URI

data class HayperEmailSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String?,
)

/**
 * Supabase passwordless email OTP client.
 *
 * The publishable key is a public client identifier; authorization is enforced by
 * Supabase Auth and RLS. Never place a service-role key or SMTP credential here.
 */
class HayperEmailOtpClient(
    backendBaseUrl: String,
    private val publishableKey: String,
    private val httpClient: OkHttpClient = OkHttpClient(),
) {
    private val baseUrl = backendBaseUrl.trimEnd('/')
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    init {
        val backendUri = URI(baseUrl)
        val secure = backendUri.scheme.equals("https", ignoreCase = true)
        val localTest = backendUri.scheme.equals("http", ignoreCase = true) &&
            (backendUri.host == "localhost" || backendUri.host == "127.0.0.1")
        require(secure || localTest) { "A secure HTTPS backend URL is required." }
        require(publishableKey.isNotBlank()) { "A Supabase publishable key is required." }
    }

    suspend fun sendCode(email: String) = withContext(Dispatchers.IO) {
        val normalizedEmail = email.trim().lowercase()
        require(normalizedEmail.matches(Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))) {
            "Enter a valid email address."
        }
        post("otp", JSONObject().put("email", normalizedEmail).put("create_user", true))
    }

    suspend fun verifyCode(email: String, code: String): HayperEmailSession = withContext(Dispatchers.IO) {
        val normalizedEmail = email.trim().lowercase()
        val normalizedCode = code.trim()
        require(normalizedCode.matches(Regex("^\\d{6}$"))) { "Enter the 6-digit email code." }
        val result = post(
            "verify",
            JSONObject().put("email", normalizedEmail).put("token", normalizedCode).put("type", "email"),
        )
        HayperEmailSession(
            accessToken = result.getString("access_token"),
            refreshToken = result.getString("refresh_token"),
            userId = result.getJSONObject("user").getString("id"),
            email = result.optJSONObject("user")?.optString("email")?.takeIf { !it.isNullOrBlank() },
        )
    }


    /** Refreshes an expired access token using Supabase's rotating refresh token. */
    suspend fun refreshSession(session: HayperEmailSession): HayperEmailSession = withContext(Dispatchers.IO) {
        require(session.refreshToken.isNotBlank()) { "A refresh token is required." }
        val result = post(
            "token?grant_type=refresh_token",
            JSONObject().put("refresh_token", session.refreshToken),
        )
        val user = result.optJSONObject("user")
        val refreshedUserId = user?.optString("id").orEmpty()
        if (refreshedUserId.isNotBlank() && refreshedUserId != session.userId) {
            throw IOException("Refreshed account identity did not match the signed-in account.")
        }
        HayperEmailSession(
            accessToken = result.getString("access_token"),
            refreshToken = result.optString("refresh_token").takeIf { it.isNotBlank() } ?: session.refreshToken,
            userId = refreshedUserId.ifBlank { session.userId },
            email = user?.optString("email")?.takeIf { !it.isNullOrBlank() } ?: session.email,
        )
    }

    private fun post(path: String, payload: JSONObject): JSONObject {
        val request = Request.Builder()
            .url("$baseUrl/auth/v1/$path")
            .header("apikey", publishableKey)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .post(payload.toString().toRequestBody(jsonType))
            .build()
        httpClient.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val message = runCatching { JSONObject(body).optString("msg").ifBlank { JSONObject(body).optString("message") } }.getOrNull()
                throw IOException(message?.takeIf { it.isNotBlank() } ?: "Email sign-in failed (HTTP ${response.code}).")
            }
            if (body.isBlank()) return JSONObject()
            return JSONObject(body)
        }
    }
}
