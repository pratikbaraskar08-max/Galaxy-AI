package com.hayperai.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONObject

private val Purple = Color(0xFF8B43D6)
private val Ink = Color(0xFF21172B)
private val Muted = Color(0xFF756C7D)
private val Canvas = Color(0xFFF8F6FB)

class StudioActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Purple, background = Canvas)) {
                StudioScreen()
            }
        }
    }
}

@Composable
private fun StudioMetricCard(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = modifier
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, color = Muted, fontSize = 11.sp)
            Text(value.toString(), color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StudioScreen() {
    val api = remember { StudioBackendClient() }
    val scope = rememberCoroutineScope()
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var session by remember { mutableStateOf<StudioSession?>(null) }
    var overview by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("Sign in with your owner email. Admin access is checked by the server.") }
    var busy by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.hayper_ai_logo_mark),
                contentDescription = "HAYPER AI logo",
                modifier = Modifier.size(76.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.height(10.dp))
            Text("HAYPER AI STUDIO", color = Purple, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(if (session == null) "Owner sign in" else "Owner dashboard", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("Private management app • server-verified access", color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(22.dp))

            if (overview == null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Owner email") },
                            singleLine = true,
                            enabled = session == null && !busy,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (session == null) {
                            Button(
                                enabled = !busy && email.contains("@"),
                                onClick = {
                                    busy = true
                                    status = "Sending verification code…"
                                    scope.launch {
                                        status = runCatching { api.sendCode(email); "If email OTP is enabled, a verification code has been sent." }
                                            .getOrElse { "Could not send code: ${it.message}" }
                                        busy = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Send email code") }
                            OutlinedTextField(
                                value = code,
                                onValueChange = { code = it.filter(Char::isDigit).take(6) },
                                label = { Text("6-digit code") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                enabled = !busy && code.length == 6 && email.contains("@"),
                                onClick = {
                                    busy = true
                                    status = "Verifying account and checking Studio role…"
                                    scope.launch {
                                        runCatching {
                                            val signedIn = api.verifyCode(email, code)
                                            val liveOverview = api.loadOverview(signedIn)
                                            session = signedIn
                                            overview = liveOverview
                                            status = "Owner/admin access verified by backend."
                                        }.onFailure {
                                            status = it.message ?: "Sign-in failed."
                                        }
                                        busy = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Verify & open Studio") }
                        } else {
                            Text("Signed in, but dashboard data is not available.", color = Muted)
                        }
                    }
                }
            } else {
                val payload = remember(overview) { runCatching { JSONObject(overview.orEmpty()) }.getOrNull() }
                val metrics = payload?.optJSONObject("overview")
                Text("Live overview", color = Ink, fontWeight = FontWeight.Bold, fontSize = 21.sp)
                Text("Server-verified account and usage metrics", color = Muted, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StudioMetricCard("Total users", metrics?.optInt("total_users", 0) ?: 0, Modifier.weight(1f))
                    StudioMetricCard("Subscriptions", metrics?.optInt("total_subscriptions", 0) ?: 0, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StudioMetricCard("Usage · 24h", metrics?.optInt("usage_events_last_24h", 0) ?: 0, Modifier.weight(1f))
                    StudioMetricCard("Unsuccessful · 24h", metrics?.optInt("unsuccessful_usage_events_last_24h", 0) ?: 0, Modifier.weight(1f))
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Recent admin activity", color = Ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        val events = payload?.optJSONArray("recent_audit_events")
                        if (events == null || events.length() == 0) {
                            Text("No recent audit events.", color = Muted, fontSize = 12.sp)
                        } else {
                            for (index in 0 until events.length()) {
                                val event = events.optJSONObject(index) ?: continue
                                Text(event.optString("action", "Admin event"), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text("${event.optString("outcome", "Recorded")} • ${event.optString("created_at", "")}", color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Privacy & security", color = Ink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(payload?.optString("privacy").orEmpty(), color = Muted, fontSize = 12.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        enabled = !busy && session != null,
                        onClick = {
                            busy = true
                            scope.launch {
                                runCatching { api.loadOverview(session!!) }
                                    .onSuccess {
                                        overview = it
                                        status = "Dashboard refreshed from the secure backend."
                                    }
                                    .onFailure {
                                        status = "Refresh failed: ${it.message}"
                                    }
                                busy = false
                            }
                        }
                    ) { Text(if (busy) "Refreshing…" else "Refresh") }
                    Button(onClick = {
                        session = null
                        overview = null
                        email = ""
                        code = ""
                        status = "Signed out. Sign in again to access Studio."
                    }) { Text("Log out") }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(status, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(16.dp))
            Text(
                "Security: OTP proves account ownership only. The server must separately approve the owner/admin role. No client-side email matching grants admin rights. Dashboard access fails closed when the backend rejects the role.",
                color = Muted,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(12.dp))
            Text("Payments and owner bootstrap are not activated by this app.", color = Muted, fontSize = 12.sp)
        }
    }
}
