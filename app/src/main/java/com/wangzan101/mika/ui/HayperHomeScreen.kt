package com.wangzan101.mika.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HayperPurple = Color(0xFF6750A4)
private val HayperInk = Color(0xFF24212B)
private val HayperMuted = Color(0xFF716D79)
private val HayperCanvas = Color(0xFFF8F7FB)

@Composable
fun HayperHomeScreen(
    onOpenChat: () -> Unit,
    onOpenWebSearch: () -> Unit,
    onOpenCode: () -> Unit,
    onOpenImages: () -> Unit,
    onOpenVideo: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenFiles: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPlans: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HayperCanvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 26.dp),
    ) {
        Text("HAYPER AI", color = HayperPurple, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Spacer(Modifier.height(28.dp))
        Text("What will you create today?", color = HayperInk, fontSize = 29.sp, lineHeight = 35.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text("Your AI workspace for ideas, research and creation.", color = HayperMuted, fontSize = 15.sp)
        Spacer(Modifier.height(22.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(Modifier.padding(18.dp)) {
                Text("Start with AI Chat", color = HayperInk, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Ask a question, write something, or get help with a task.", color = HayperMuted, fontSize = 14.sp)
                Spacer(Modifier.height(16.dp))
                Button(onClick = onOpenChat, modifier = Modifier.fillMaxWidth()) {
                    Text("Open AI Chat")
                }
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Your workspace", color = HayperInk, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        FeatureRow("Web Search", "Research the web and explore sources", onOpenWebSearch)
        FeatureRow("Code Studio", "Build, explain and review code", onOpenCode)
        FeatureRow("Image Studio", "Create or edit images with a connected model", onOpenImages)
        FeatureRow("Video Motion", "Video tools and motion workflows", onOpenVideo)
        FeatureRow("Voice Studio", "Speech and voice tools", onOpenVoice)
        FeatureRow("My Files", "Your saved files and projects", onOpenFiles)

        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onOpenSettings, modifier = Modifier.weight(1f)) { Text("Settings") }
            OutlinedButton(onClick = onOpenPlans, modifier = Modifier.weight(1f)) { Text("Plans") }
        }
        Spacer(Modifier.height(24.dp))
        Text("Provider note: AI generation, live search and media tools need their supported provider or model to be connected.", color = HayperMuted, fontSize = 12.sp, lineHeight = 17.sp)
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun FeatureRow(title: String, description: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(title, color = HayperInk, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Text(description, color = HayperMuted, fontSize = 13.sp)
        }
    }
}
