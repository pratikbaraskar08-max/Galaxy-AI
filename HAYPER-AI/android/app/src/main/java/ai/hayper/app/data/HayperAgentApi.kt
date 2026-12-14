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
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put

data class HayperAgentStep(val title: String, val detail: String)
data class HayperAgentProposal(val title: String, val reason: String, val riskLevel: String)
data class HayperAgentPlan(
    val summary: String,
    val steps: List<HayperAgentStep>,
    val approvalsRequired: List<String>,
    val proposedActions: List<HayperAgentProposal>,
    val note: String
)

object HayperAgentApi {
    private val http = HttpClient(Android)

    suspend fun createPlan(accessToken: String, task: String): HayperAgentPlan {
        val payload = buildJsonObject { put("task", task) }
        val response = http.post("${BuildConfig.SUPABASE_URL}/functions/v1/hayper-agent-plan") {
            header(HttpHeaders.Authorization, "Bearer $accessToken")
            header("apikey", BuildConfig.SUPABASE_PUBLISHABLE_KEY)
            contentType(ContentType.Application.Json)
            setBody(payload.toString())
        }
        val parsed = runCatching { Json.parseToJsonElement(response.bodyAsText()).jsonObject }.getOrNull()
        if (response.status.value !in 200..299) {
            val message = parsed?.get("error")?.jsonPrimitive?.contentOrNull
            throw IllegalStateException(message ?: "The Agent could not create a plan.")
        }
        val plan = parsed?.get("plan")?.jsonObject
            ?: throw IllegalStateException("The Agent returned an invalid plan.")
        val steps = plan["steps"]?.let { element ->
            element.toString().let { raw ->
                runCatching {
                    Json.parseToJsonElement(raw).let { array ->
                        array.jsonArray.map { item ->
                            val obj = item.jsonObject
                            HayperAgentStep(
                                obj["title"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                                obj["detail"]?.jsonPrimitive?.contentOrNull.orEmpty()
                            )
                        }
                    }
                }.getOrNull()
            }
        }.orEmpty()
        val approvals = plan["approvals_required"]?.let { element ->
            runCatching { element.jsonArray.mapNotNull { it.jsonPrimitive.contentOrNull } }.getOrNull()
        }.orEmpty()
        val proposedActions = plan["proposed_actions"]?.let { element ->
            runCatching {
                element.jsonArray.map { item ->
                    val obj = item.jsonObject
                    val risk = obj["risk_level"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    HayperAgentProposal(
                        obj["title"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                        obj["reason"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                        if (risk in listOf("low", "medium", "high")) risk else "medium"
                    )
                }
            }.getOrNull()
        }.orEmpty()
        if (steps.isEmpty()) throw IllegalStateException("The Agent returned no actionable steps.")
        return HayperAgentPlan(
            summary = plan["summary"]?.jsonPrimitive?.contentOrNull.orEmpty(),
            steps = steps,
            approvalsRequired = approvals,
            proposedActions = proposedActions,
            note = plan["note"]?.jsonPrimitive?.contentOrNull.orEmpty()
        )
    }
}
