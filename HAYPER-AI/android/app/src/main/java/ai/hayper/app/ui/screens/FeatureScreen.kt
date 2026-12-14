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
