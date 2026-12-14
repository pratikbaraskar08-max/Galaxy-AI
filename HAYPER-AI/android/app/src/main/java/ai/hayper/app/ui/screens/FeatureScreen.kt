package ai.hayper.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.hayper.app.data.HayperChatApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import ai.hayper.app.data.FeatureCatalog
import ai.hayper.app.ui.screens.ChatScreen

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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                feature?.title ?: "Feature unavailable",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))
            Text(
                feature?.description ?: "This workspace could not be found.",
                color = Color(0xFF777386)
            )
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
    var task by remember { mutableStateOf("") }
    var plan by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Scaffold(topBar = { TopAppBar(title = { Text("AI Agent") }, navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("What should I work on?", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = task, onValueChange = { task = it }, modifier = Modifier.fillMaxWidth(), minLines = 3, label = { Text("Your task") }, enabled = !loading)
            Button(onClick = {
                loading = true; error = null; plan = null
                scope.launch {
                    try {
                        val token = getAccessToken() ?: throw IllegalStateException("Please sign in again.")
                        val prompt = "You are HAYPER AI Agent. Create a step-by-step plan for this task: " + task + ". Reply in the same language. Include goal, numbered steps, tools needed, risks, and actions needing user approval. Do not claim to execute actions. Plan only."
                        plan = HayperChatApi.send(token, prompt, emptyList())
                    } catch (e: CancellationException) { throw e }
                    catch (e: Exception) { error = e.message ?: "Could not create plan." }
                    finally { loading = false }
                }
            }, enabled = task.isNotBlank() && !loading, modifier = Modifier.fillMaxWidth()) {
                if (loading) CircularProgressIndicator(modifier = Modifier.height(18.dp), strokeWidth = 2.dp) else Text("Create AI task plan")
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            plan?.let { Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F0FF))) { Column(Modifier.padding(16.dp)) { Text("Your AI Agent plan", fontWeight = FontWeight.Bold); Spacer(Modifier.height(8.dp)); Text(it); Text("Plan only — no external action was performed.", color = Color(0xFF7652B5), fontSize = 12.sp) } } }
            Text("Safety: approval is required before spending money, sending messages, deleting files, or sharing private data.", color = Color(0xFF777386), fontSize = 13.sp)
        }
    }
}
