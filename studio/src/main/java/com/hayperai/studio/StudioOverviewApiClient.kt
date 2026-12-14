package com.hayperai.studio

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException

data class StudioOverview(
    val totalUsers: Int,
    val totalSubscriptions: Int,
    val usageEventsLast24Hours: Int,
    val unsuccessfulUsageEventsLast24Hours: Int,
)

data class StudioAuditItem(
    val action: String,
    val outcome: String,
    val createdAt: String,
)

/**
 * Calls the role-protected Studio overview endpoint using the signed-in user's access token.
 * Admin authorization is enforced server-side; this client cannot grant or assume a role.
 */
class StudioOverviewApiClient(
    backendBaseUrl: String,
    private val httpClient: OkHttpClient = OkHttpClient(),
) {
    private val endpoint = backendBaseUrl.toHttpUrl().newBuilder()
        .addPathSegments("functions/v1/studio-overview")
        .build()

    suspend fun load(accessToken: String): Pair<StudioOverview, List<StudioAuditItem>> =
        withContext(Dispatchers.IO) {
            require(accessToken.isNotBlank()) { "A signed-in Studio access token is required." }
            val request = Request.Builder()
                .url(endpoint)
                .header("Authorization", "Bearer $accessToken")
                .header("Accept", "application/json")
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("Studio overview request failed with HTTP ${response.code}.")
                }
                val root = JSONObject(body)
                val overview = root.getJSONObject("overview")
                val auditJson = root.optJSONArray("recent_audit_events")
                val audit = buildList {
                    if (auditJson != null) {
                        for (index in 0 until auditJson.length()) {
                            val item = auditJson.getJSONObject(index)
                            add(
                                StudioAuditItem(
                                    action = item.optString("action"),
                                    outcome = item.optString("outcome"),
                                    createdAt = item.optString("created_at"),
                                )
                            )
                        }
                    }
                }
                StudioOverview(
                    totalUsers = overview.optInt("total_users"),
                    totalSubscriptions = overview.optInt("total_subscriptions"),
                    usageEventsLast24Hours = overview.optInt("usage_events_last_24h"),
                    unsuccessfulUsageEventsLast24Hours = overview.optInt("unsuccessful_usage_events_last_24h"),
                ) to audit
            }
        }
}
