package com.wangzan101.mika.home.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.foundation.Image
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wangzan101.mika.R
import com.wangzan101.mika.ui.components.MikaButton
import com.wangzan101.mika.ui.components.MikaTextField
import kotlinx.coroutines.launch

private val HayperPurple = Color(0xFF6750A4)
private val HayperInk = Color(0xFF24212B)
private val HayperMuted = Color(0xFF716D79)
private val HayperCanvas = Color(0xFFF8F7FB)

@Composable
fun HayperHomeScreen(
    onOpenChat: () -> Unit,
    onSendPrompt: (String) -> Unit,
    onOpenWebSearch: () -> Unit,
    onOpenCode: () -> Unit,
    onOpenImages: () -> Unit,
    onOpenVideo: () -> Unit,
    onOpenVoice: () -> Unit,
    onOpenFiles: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPlans: () -> Unit,
) {
    var prompt by rememberSaveable { mutableStateOf("") }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navigationItems = listOf(
        "Home" to { },
        "AI Chat" to onOpenChat,
        "Web Search" to onOpenWebSearch,
        "Code Studio" to onOpenCode,
        "Video Motion" to onOpenVideo,
        "Image Studio" to onOpenImages,
        "Voice Studio" to onOpenVoice,
        "My Files" to onOpenFiles,
        "Settings & Connections" to onOpenSettings,
    )
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(Modifier.padding(horizontal = 12.dp, vertical = 22.dp)) {
                    Text("HAYPER AI", color = HayperPurple, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(18.dp))
                    navigationItems.forEach { (label, action) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable {
                                scope.launch {
                                    drawerState.close()
                                    action()
                                }
                            }.padding(horizontal = 12.dp, vertical = 15.dp),
                        ) {
                            Text(label, color = HayperInk, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        },
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HayperCanvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 26.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                "☰",
                modifier = Modifier.clickable { scope.launch { drawerState.open() } }.padding(4.dp),
                color = HayperPurple,
                fontSize = 22.sp,
            )
            Image(
                painter = painterResource(R.drawable.hayper_ai_logo_mark),
                contentDescription = "HAYPER AI purple robot logo",
                modifier = Modifier.size(34.dp),
            )
            Text(
                "HAYPER AI",
                color = HayperPurple,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                "Workspace preview",
                modifier = Modifier
                    .background(Color.White, RoundedCornerShape(50.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                color = HayperMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
        }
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
                MikaButton(text = "Open AI Chat", onClick = onOpenChat, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                MikaTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Message HAYPER AI...") },
                    minLines = 2,
                    maxLines = 5,
                )
                Spacer(Modifier.height(10.dp))
                MikaButton(
                    text = "Send message",
                    onClick = {
                        val message = prompt.trim()
                        if (message.isNotEmpty()) {
                            onSendPrompt(message)
                            prompt = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("Try a prompt", color = HayperInk, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(9.dp))
        PromptSuggestion("Explain a difficult topic simply", onClick = { prompt = "Explain a difficult topic simply, with clear examples." })
        PromptSuggestion("Research an idea and summarize sources", onClick = { prompt = "Research this idea and give me a concise, source-aware summary: " })
        PromptSuggestion("Help me build an app feature", onClick = { prompt = "Help me design and implement an app feature. First clarify the requirements." })

        Spacer(Modifier.height(24.dp))
        Text("Workspace preview", color = HayperInk, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text("Choose a studio to continue your work.", color = HayperMuted, fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        FeatureRow("Web Search", "Research the web and explore sources", onOpenWebSearch)
        FeatureRow("Code Studio", "Build, explain and review code", onOpenCode)
        FeatureRow("Image Studio", "Create or edit images with a connected model", onOpenImages)
        FeatureRow("Video Motion", "Video tools and motion workflows", onOpenVideo)
        FeatureRow("Voice Studio", "Speech and voice tools", onOpenVoice)
        FeatureRow("My Files", "Your saved files and projects", onOpenFiles)

        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MikaButton(text = "Settings", onClick = onOpenSettings, modifier = Modifier.weight(1f), kind = com.wangzan101.mika.ui.components.ButtonKind.Secondary)
            MikaButton(text = "Plans", onClick = onOpenPlans, modifier = Modifier.weight(1f), kind = com.wangzan101.mika.ui.components.ButtonKind.Secondary)
        }
        Spacer(Modifier.height(24.dp))
        Text("Provider note: AI generation, live search and media tools need their supported provider or model to be connected.", color = HayperMuted, fontSize = 12.sp, lineHeight = 17.sp)
        Spacer(Modifier.height(12.dp))
    }
    }
}

@Composable
private fun PromptSuggestion(text: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 13.dp),
            color = HayperInk,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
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
