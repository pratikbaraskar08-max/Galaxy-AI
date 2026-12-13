package com.hayperai.studio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

internal data class StudioSession(val accessToken: String, val refreshToken: String)

internal class StudioBackendClient(
    private val baseUrl: String = "https://hfosnbooorolxcufmxxm.supabase.co",
    private val publishableKey: String = "sb_publishable_yWpDnLz7L8Dml5v6XvDqQQ_8zb9mC-Z",
    private val http: OkHttpClient = OkHttpClient(),
) {
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    suspend fun sendCode(email: String) = withContext(Dispatchers.IO) {
        postAuth("otp", """{"email":"${email.trim().lowercase().jsonEscaped()}","create_user":true}""")
    }

    suspend fun verifyCode(email: String, code: String): StudioSession = withContext(Dispatchers.IO) {
        val result = postAuth(
            "verify",
            """{"email":"${email.trim().lowercase().jsonEscaped()}","token":"${code.trim().jsonEscaped()}","type":"email"}""",
        )
        StudioSession(
            result.jsonString("access_token") ?: throw IOException("Email verification response did not include an access token."),
            result.jsonString("refresh_token") ?: throw IOException("Email verification response did not include a refresh token."),
        )
    }

    suspend fun loadOverview(session: StudioSession): String = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("$baseUrl/functions/v1/studio-overview")
            .header("Authorization", "Bearer ${session.accessToken}")
            .header("apikey", publishableKey)
            .header("Accept", "application/json")
            .get()
            .build()
        http.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (response.code == 401 || response.code == 403) {
                throw SecurityException("This account does not have the HAYPER AI STUDIO owner/admin role.")
            }
            if (!response.isSuccessful) throw IOException("Studio overview failed (HTTP ${response.code}).")
            if (body.isBlank()) throw IOException("Studio returned an empty response.")
            body
        }
    }

    private fun postAuth(path: String, payload: String): String {
        val request = Request.Builder()
            .url("$baseUrl/auth/v1/$path")
            .header("apikey", publishableKey)
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .post(payload.toRequestBody(jsonType))
            .build()
        http.newCall(request).execute().use { response ->
            val body = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val message = body.jsonString("msg")?.takeIf { it.isNotBlank() }
                    ?: body.jsonString("message")?.takeIf { it.isNotBlank() }
                throw IOException(message?.takeIf { it.isNotBlank() } ?: "Email verification failed (HTTP ${response.code}).")
            }
            return body
        }
    }
}

private fun String.jsonEscaped(): String =
    replace("\\", "\\\\").replace("\"", "\\\"")

private fun String.jsonString(key: String): String? {
    val pattern = Regex("\"\${Regex.escape(key)}\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"")
    return pattern.find(this)?.groupValues?.get(1)
        ?.replace("\\\"", "\"")
        ?.replace("\\\\", "\\")
}
