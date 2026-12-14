package ai.hayper.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.hayper.app.R
import ai.hayper.app.data.FeatureCatalog
import ai.hayper.app.data.FeatureDestination

private val Muted = Color(0xFF777386)
private val Canvas = Color(0xFFF8F7FC)
private val Purple = Color(0xFF6D4AFF)
private val Ink = Color(0xFF191627)
private val SoftPurple = Color(0xFFF0ECFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onOpenFeature: (String, String) -> Unit,
    onSignOut: () -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    val suggestions = listOf(
        "Create a cinematic video script",
        "Build a responsive website",
        "Explain a topic in simple Hindi",
        "Write a 3D animation prompt"
    )

    Scaffold(
        containerColor = Canvas,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color(0xFF080513), RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.ic_hayper_mark),
                                contentDescription = "HAYPER AI logo",
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("HAYPER AI", fontWeight = FontWeight.Bold, color = Ink, fontSize = 18.sp)
                            Text("YOUR CREATIVE COMMAND CENTER", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.Default.Logout, contentDescription = "Sign out", tint = Muted)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 1.dp
                ) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Surface(color = SoftPurple, shape = RoundedCornerShape(50.dp)) {
                            Text(
                                "✦  One workspace. Many possibilities.",
                                color = Purple,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            "What will you create today?",
                            color = Ink,
                            fontSize = 27.sp,
                            lineHeight = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Chat, research, code and create — all from one AI workspace.",
                            color = Muted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(top = 8.dp, bottom = 18.dp)
                        )
                        OutlinedTextField(
                            value = prompt,
                            onValueChange = { prompt = it },
                            modifier = Modifier.fillMaxWidth().height(116.dp),
                            placeholder = { Text("Message HAYPER AI...") },
                            trailingIcon = {
                                Icon(Icons.Default.AttachFile, contentDescription = "Attach file")
                            },
                            shape = RoundedCornerShape(16.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = { onOpenFeature("ai-chat", prompt.trim()) },
                                enabled = prompt.isNotBlank()
                            ) {
                                Text("Send")
                                Spacer(Modifier.width(7.dp))
                                Icon(Icons.Default.ArrowUpward, contentDescription = null)
                            }
                        }
                    }
                }
            }
            item {
                Text("Try a prompt", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { suggestion ->
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(50.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE8E3F5)),
                            modifier = Modifier.clickable { prompt = suggestion }
                        ) {
                            Text(
                                suggestion,
                                color = Muted,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Explore your workspace", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("All tools", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            items(FeatureCatalog.all, key = { it.id }) { feature ->
                FeatureCard(feature = feature, onClick = { onOpenFeature(feature.id, "") })
            }
            item {
                Surface(
                    color = Color(0xFFEFEAFB),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)
                ) {
                    Text(
                        "Connect your AI providers in Settings to enable live chat, search, image, video and voice generation.",
                        color = Muted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureCard(feature: FeatureDestination, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(SoftPurple, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(featureIcon(feature.id), contentDescription = null, tint = Purple)
            }
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(feature.title, color = Ink, fontWeight = FontWeight.SemiBold)
                Text(feature.description, color = Muted, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Muted)
        }
    }
}

private fun featureIcon(id: String): ImageVector = when (id) {
    "ai-chat" -> Icons.Default.Chat
    "web-search" -> Icons.Default.Public
    "code-studio" -> Icons.Default.Code
    "cloud-google" -> Icons.Default.Folder
    "video-studio" -> Icons.Default.Movie
    "image-studio" -> Icons.Default.Image
    "voice-studio" -> Icons.Default.RecordVoiceOver
    "my-files" -> Icons.Default.Folder
    else -> Icons.Default.Settings
}
