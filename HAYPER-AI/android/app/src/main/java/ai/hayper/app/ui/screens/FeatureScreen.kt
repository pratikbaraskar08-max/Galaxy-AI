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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
        AgentWorkspace(onBack = onBack)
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


@Composable
private fun AgentWorkspace(onBack: () -> Unit) {
    var task by remember { mutableStateOf("") }
    var showPlan by remember { mutableStateOf(false) }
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("What should I work on?", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(
                "Describe a goal. The Agent workspace will help organize it into clear steps.",
                color = Color(0xFF777386)
            )
            OutlinedTextField(
                value = task,
                onValueChange = { task = it },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                label = { Text("Your task") },
                placeholder = { Text("Example: Research a topic and prepare a short report") }
            )
            Button(
                onClick = { showPlan = task.isNotBlank() },
                enabled = task.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create task plan")
            }
            if (showPlan) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3F0FF))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Task plan preview", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Goal: $task")
                        Text("1. Understand the goal and identify required information.")
                        Text("2. Break the work into smaller steps.")
                        Text("3. Prepare the result and check it.")
                        Text("4. Ask for your approval before any sensitive action.")
                        Text(
                            "Preview only — connected tools and live task execution are not enabled yet.",
                            color = Color(0xFF7652B5),
                            fontSize = 12.sp
                        )
                    }
                }
                OutlinedButton(onClick = { showPlan = false }, modifier = Modifier.fillMaxWidth()) {
                    Text("Clear plan")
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
