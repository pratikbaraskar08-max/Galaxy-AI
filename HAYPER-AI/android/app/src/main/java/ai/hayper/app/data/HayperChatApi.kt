package ai.hayper.app.data

import ai.hayper.app.BuildConfig
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

data class HayperChatMessage(val role: String, val content: String)

object HayperChatApi {
    private val http = HttpClient(Android)

    suspend fun send(accessToken: String, message: String, history: List<HayperChatMessage>): String {
        val payload = buildJsonObject {
            put("message", message)
            putJsonArray("history") {
                history.takeLast(12).forEach { item ->
                    add(buildJsonObject {
                        put("role", item.role)
                        put("content", item.content)
                    })
                }
            }
        }
        val response = http.post("${BuildConfig.SUPABASE_URL}/functions/v1/hayper-chat") {
            header(HttpHeaders.Authorization, "Bearer $accessToken")
            header("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
            contentType(ContentType.Application.Json)
            setBody(payload.toString())
        }
        val parsed = runCatching { Json.parseToJsonElement(response.bodyAsText()).jsonObject }.getOrNull()
        if (response.status.value !in 200..299) {
            val messageText = parsed?.get("error")?.jsonPrimitive?.contentOrNull
            throw IllegalStateException(messageText ?: "HAYPER AI could not complete the request.")
        }
        return parsed?.get("answer")?.jsonPrimitive?.contentOrNull
            ?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("HAYPER AI returned an empty response.")
    }
}