package ai.hayper.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Purple = Color(0xFF6D4AFF)
private val Ink = Color(0xFF191627)
private val Muted = Color(0xFF777386)
private val Canvas = Color(0xFFF8F7FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { HayperTheme { HayperRoot() } }
    }
}

@Composable
private fun HayperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Purple, background = Canvas, surface = Color.White,
            onPrimary = Color.White, onBackground = Ink, onSurface = Ink
        ),
        content = content
    )
}

@Composable
private fun HayperRoot() {
    var previewDashboard by remember { mutableStateOf(false) }
    if (previewDashboard) Dashboard(onSignOut = { previewDashboard = false })
    else SignInScreen(onPreview = { previewDashboard = true })
}

@Composable
private fun SignInScreen(onPreview: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var createAccount by remember { mutableStateOf(false) }
    Surface(Modifier.fillMaxSize(), color = Canvas) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                Modifier.size(76.dp).background(Purple, RoundedCornerShape(25.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SmartToy, null, tint = Color.White, modifier = Modifier.size(43.dp))
            }
            Spacer(Modifier.height(18.dp))
            Text("HAYPER AI", fontSize = 29.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Your AI workspace", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(36.dp))
            Text(if (createAccount) "Create your account" else "Welcome back", fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
            Text("Sign in securely to continue", color = Muted, modifier = Modifier.padding(top = 7.dp, bottom = 22.dp))
            OutlinedTextField(email, { email = it }, label = { Text("Email address") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(password, { password = it }, label = { Text("Password") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { },
                enabled = false,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) { Text(if (createAccount) "Create account" else "Sign in") }
            TextButton(onClick = { createAccount = !createAccount }) {
                Text(if (createAccount) "Already have an account? Sign in" else "Create a new account")
            }
            OutlinedButton(onClick = { }, enabled = false, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(16.dp)) {
                Icon(Icons.Default.AccountCircle, null)
                Spacer(Modifier.width(9.dp))
                Text("Continue with Google")
            }
            Text("Real sign-in is not enabled yet. Connect the authentication backend before accepting accounts.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 15.dp))
            TextButton(onClick = onPreview, modifier = Modifier.padding(top = 4.dp)) {
                Text("Preview dashboard (not signed in)")
            }
        }
    }
}

private data class ToolItem(val title: String, val subtitle: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Dashboard(onSignOut: () -> Unit) {
    val tools = listOf(
        ToolItem("AI Chat", "Ask, write, reason and plan", Icons.Default.Chat),
        ToolItem("Web Search", "Research with cited sources", Icons.Default.Public),
        ToolItem("Code Studio", "Build and debug projects", Icons.Default.Code),
        ToolItem("Cloud & Google", "Drive, Gmail and Calendar connections", Icons.Default.Cloud),
        ToolItem("Video Studio", "Edit and generate videos", Icons.Default.Movie),
        ToolItem("Image Studio", "Generate and edit images", Icons.Default.Image),
        ToolItem("Voice Studio", "Text-to-speech and voice tools", Icons.Default.RecordVoiceOver),
        ToolItem("My Files", "Your private uploads and creations", Icons.Default.Folder),
        ToolItem("Settings", "Account, privacy and providers", Icons.Default.Settings)
    )
    var selected by remember { mutableStateOf("Home") }
    var prompt by remember { mutableStateOf("") }
    Scaffold(
        containerColor = Canvas,
        topBar = {
            TopAppBar(
                title = { Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SmartToy, null, tint = Purple, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(9.dp))
                    Text("HAYPER AI", fontWeight = FontWeight.Bold)
                } },
                actions = { IconButton(onClick = onSignOut) { Icon(Icons.Default.Logout, "Sign out") } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Spacer(Modifier.height(10.dp))
                Text("What will you create today?", fontSize = 27.sp, fontWeight = FontWeight.Bold, lineHeight = 33.sp)
                Text("One workspace for your ideas, research and creativity.", color = Muted, modifier = Modifier.padding(top = 7.dp, bottom = 18.dp))
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(Modifier.padding(14.dp)) {
                        OutlinedTextField(
                            value = prompt, onValueChange = { prompt = it },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 110.dp),
                            placeholder = { Text("Message HAYPER AI...") },
                            trailingIcon = { Icon(Icons.Default.AttachFile, "Attach file") }
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Button(onClick = { selected = "AI Chat" }, enabled = prompt.isNotBlank()) {
                                Text("Start chat")
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.Default.ArrowUpward, null)
                            }
                        }
                    }
                }
            }
            item { Text("Explore your workspace", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp)) }
            items(tools.size) { index ->
                val item = tools[index]
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { selected = item.title },
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(46.dp).background(Color(0xFFF0ECFF), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                            Icon(item.icon, null, tint = Purple)
                        }
                        Spacer(Modifier.width(13.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.title, fontWeight = FontWeight.SemiBold)
                            Text(item.subtitle, color = Muted, fontSize = 12.sp)
                        }
                        Icon(Icons.Default.ChevronRight, null, tint = Muted)
                    }
                }
            }
            item {
                Text("Selected: $selected", color = Purple, fontWeight = FontWeight.Medium, modifier = Modifier.padding(vertical = 10.dp))
                Text("Provider setup is required to enable live AI, Google, media and voice generation.", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 26.dp))
            }
        }
    }
}
