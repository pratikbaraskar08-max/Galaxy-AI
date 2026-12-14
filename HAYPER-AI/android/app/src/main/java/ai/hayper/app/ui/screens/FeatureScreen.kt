package ai.hayper.app.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.hayper.app.data.FeatureCatalog
import ai.hayper.app.data.HayperAgentApi
import ai.hayper.app.data.HayperAgentApproval
import ai.hayper.app.data.HayperAgentPlan
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeatureScreen(
    featureId: String,
    initialPrompt: String = "",
    getAccessToken: suspend () -> String? = { null },
    onBack: () -> Unit
) {
    if (featureId == "ai-chat") {
        ChatScreen(initialPrompt = initialPrompt, getAccessToken = getAccessToken, onBack = onBack)
        return
    }
    val feature = FeatureCatalog.find(featureId)
    if (featureId == "settings") {
        SettingsScreen(onBack = onBack)
        return
    }
    if (featureId == "ai-agent") {
        AgentWorkspace(getAccessToken = getAccessToken, onBack = onBack)
        return
    }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(feature?.title ?: "Workspace") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(feature?.title ?: "Feature unavailable", fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            Text(feature?.description ?: "This workspace could not be found.", color = Color(0xFF777386))
            Spacer(Modifier.height(18.dp))
            Text(
                "This module is not connected yet. Its live service will be enabled only after its backend and provider tests pass.",
                color = Color(0xFF777386),
                fontSize = 13.sp
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AgentWorkspace(getAccessToken: suspend () -> String?, onBack: () -> Unit) {
    val agentModes = listOf("Task Agent", "Web Research", "Coding Agent", "File Agent", "Creative Agent")
    var selectedMode by remember { mutableStateOf(agentModes.first()) }
    var task by remember { mutableStateOf("") }
    var plan by remember { mutableStateOf<HayperAgentPlan?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var approvals by remember { mutableStateOf<List<HayperAgentApproval>>(emptyList()) }
    var approvalBusy by remember { mutableStateOf(false) }
    var approvalMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Agent") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("What should I work on?", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text("Choose an Agent role, then describe your goal.", color = Color(0xFF777386))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                agentModes.forEach { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { selectedMode = mode; plan = null; error = null },
                        label = { Text(mode) }
                    )
                }
            }
            OutlinedTextField(
                value = task,
                onValueChange = { task = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                label = { Text("Your task") },
                placeholder = { Text("Example: Research a topic and prepare a short report") },
                enabled = !loading
            )
            Button(
                onClick = {
                    scope.launch {
                        loading = true
                        error = null
                        plan = null
                        try {
                            val token = getAccessToken() ?: throw IllegalStateException("Please sign in to use AI Agent.")
                            val agentRequest = "Selected Agent role: $selectedMode\nUser task: ${task.trim()}"
                            plan = HayperAgentApi.createPlan(token, agentRequest)
                        } catch (e: Exception) {
                            error = e.message ?: "The Agent could not create a plan."
                        } finally {
                            loading = false
                        }
                    }
                },
                enabled = task.isNotBlank() && !loading,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (loading) "Creating plan..." else "Create AI task plan")
            }
            if (loading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            }
            error?.let {
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEEEE))) {
                    Text(it, modifier = Modifier.padding(14.dp), color = Color(0xFF9B2525))
                }
            }
            plan?.let { result ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F0FF))) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("$selectedMode plan", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(result.summary)
                        result.steps.forEachIndexed { index, step ->
                            Text("${index + 1}. ${step.title}", fontWeight = FontWeight.SemiBold)
                            Text(step.detail, color = Color(0xFF777386))
                        }
                        if (result.approvalsRequired.isNotEmpty()) {
                            Text("Approval required before these actions:", fontWeight = FontWeight.Bold)
                            result.approvalsRequired.forEach { Text("• $it") }
                        }
                        if (result.proposedActions.isNotEmpty()) {
                            Text("Proposed actions (not executed)", fontWeight = FontWeight.Bold)
                            result.proposedActions.forEach { action ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color.White)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(action.title, fontWeight = FontWeight.SemiBold)
                                        Text(action.reason, color = Color(0xFF777386), fontSize = 13.sp)
                                        Text("Risk: ${action.riskLevel.uppercase()}", color = Color(0xFF7652B5), fontSize = 12.sp)
                                        OutlinedButton(
                                            onClick = {
                                                scope.launch {
                                                    approvalBusy = true
                                                    approvalMessage = null
                                                    try {
                                                        val token = getAccessToken() ?: throw IllegalStateException("Please sign in first.")
                                                        val request = HayperAgentApi.createApproval(
                                                            token,
                                                            java.util.UUID.randomUUID().toString(),
                                                            action.title,
                                                            action.reason,
                                                            action.riskLevel
                                                        )
                                                        approvals = listOf(request) + approvals
                                                        approvalMessage = "Approval record created. This does not execute the proposed action."
                                                    } catch (e: Exception) {
                                                        approvalMessage = e.message ?: "Could not create approval record."
                                                    } finally {
                                                        approvalBusy = false
                                                    }
                                                }
                                            },
                                            enabled = !approvalBusy
                                        ) { Text("Create approval request") }
                                    }
                                }
                            }
                        }
                        if (result.note.isNotBlank()) Text(result.note, color = Color(0xFF7652B5), fontSize = 12.sp)
                        Text(
                            "Plan only: selecting a role does not grant tool access or execute actions.",
                            color = Color(0xFF7652B5),
                            fontSize = 12.sp
                        )
                    }
                }
                OutlinedButton(
                    onClick = { plan = null; error = null },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Clear plan") }
            }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Approval requests", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                approvalBusy = true
                                approvalMessage = null
                                try {
                                    val token = getAccessToken() ?: throw IllegalStateException("Please sign in first.")
                                    approvals = HayperAgentApi.listApprovals(token)
                                    approvalMessage = "Approval requests refreshed."
                                } catch (e: Exception) {
                                    approvalMessage = e.message ?: "Could not load approval requests."
                                } finally {
                                    approvalBusy = false
                                }
                            }
                        },
                        enabled = !approvalBusy,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (approvalBusy) "Please wait..." else "Refresh requests") }
                    approvalMessage?.let { Text(it, color = Color(0xFF7652B5), fontSize = 12.sp) }
                    if (approvals.isEmpty()) {
                        Text("No approval requests loaded. Tap Refresh requests.", color = Color(0xFF777386), fontSize = 13.sp)
                    }
                    approvals.forEach { request ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Request: ${request.actionKey}", fontWeight = FontWeight.SemiBold)
                            Text("Status: ${request.status.uppercase()} • Expires: ${request.expiresAt}", color = Color(0xFF777386), fontSize = 12.sp)
                            if (request.status == "pending") {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            scope.launch {
                                                approvalBusy = true
                                                try {
                                                    val token = getAccessToken() ?: throw IllegalStateException("Please sign in first.")
                                                    val updated = HayperAgentApi.decideApproval(token, request.id, "approved")
                                                    approvals = approvals.map { if (it.id == updated.id) updated else it }
                                                    approvalMessage = "Approval recorded only; no action was executed."
                                                } catch (e: Exception) {
                                                    approvalMessage = e.message ?: "Could not approve request."
                                                } finally { approvalBusy = false }
                                            }
                                        },
                                        enabled = !approvalBusy
                                    ) { Text("Approve") }
                                    OutlinedButton(
                                        onClick = {
                                            scope.launch {
                                                approvalBusy = true
                                                try {
                                                    val token = getAccessToken() ?: throw IllegalStateException("Please sign in first.")
                                                    val updated = HayperAgentApi.decideApproval(token, request.id, "rejected")
                                                    approvals = approvals.map { if (it.id == updated.id) updated else it }
                                                    approvalMessage = "Request rejected."
                                                } catch (e: Exception) {
                                                    approvalMessage = e.message ?: "Could not reject request."
                                                } finally { approvalBusy = false }
                                            }
                                        },
                                        enabled = !approvalBusy
                                    ) { Text("Reject") }
                                }
                            }
                        }
                    }
                    Text(
                        "Important: approval records consent only. No external tool or task runs after approval yet.",
                        color = Color(0xFF9B5B20),
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("Safety rule", fontWeight = FontWeight.SemiBold)
            Text(
                "The Agent must ask before spending money, sending messages, deleting files, or sharing private data.",
                color = Color(0xFF777386),
                fontSize = 13.sp
            )
        }
    }
}
