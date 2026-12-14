package ai.hayper.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings & Connections") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Your HAYPER AI workspace", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                "Manage the app foundation and see which services are ready. A status is only marked connected when a real provider integration is configured and verified.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            SettingStatusCard(
                icon = { Icon(Icons.Default.Lock, contentDescription = null) },
                title = "Account & security",
                status = "Supabase authentication foundation added",
                detail = "Email sign-in, account creation, password recovery and encrypted session storage are in the app. Live account sign-in still needs a successful device test."
            )
            SettingStatusCard(
                icon = { Icon(Icons.Default.Cloud, contentDescription = null) },
                title = "AI provider",
                status = "Backend endpoint configured",
                detail = "AI Chat calls the HAYPER AI backend. A successful live response has not yet been verified. Provider secrets must stay on the server, not inside the Android app."
            )
            SettingStatusCard(
                icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                title = "Creative services",
                status = "Not connected yet",
                detail = "Image generation, video generation/editing and voice generation require separate provider integrations and may require paid API credits."
            )
            SettingStatusCard(
                icon = { Icon(Icons.Default.Payments, contentDescription = null) },
                title = "Plans & payments",
                status = "Payment setup intentionally pending",
                detail = "Planned pricing: Free ₹0 and Pro ₹399/month. No bank account, payment gateway or live charge has been enabled."
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "Privacy note: never paste passwords, OTPs, service-role keys or private API secrets into public code.",
                color = Color(0xFF8A5A20),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun SettingStatusCard(
    icon: @Composable () -> Unit,
    title: String,
    status: String,
    detail: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                icon()
                Text(title, fontWeight = FontWeight.SemiBold)
            }
            Text(status, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
