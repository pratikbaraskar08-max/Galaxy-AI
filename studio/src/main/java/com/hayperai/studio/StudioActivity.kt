package com.hayperai.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Purple = Color(0xFF8B43D6)
private val Ink = Color(0xFF21172B)
private val Muted = Color(0xFF756C7D)
private val Canvas = Color(0xFFF8F6FB)

class StudioActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Purple, background = Canvas)) {
                StudioHome()
            }
        }
    }
}

@Composable
private fun StudioHome() {
    Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("HAYPER AI STUDIO", color = Purple, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Owner dashboard", color = Ink, fontSize = 29.sp, fontWeight = FontWeight.Bold)
            Text("Manage both HAYPER AI apps from one secure workspace.", color = Muted, fontSize = 14.sp)
            StatusCard()
            Text("Management", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            StudioTile("Users & accounts", "Account status, roles and access")
            StudioTile("Free access grants", "Give selected people complimentary Free or Pro access; set expiry or revoke")
            StudioTile("Subscriptions", "Free ₹0 · Pro ₹399/month · Pro ₹1,299/year")
            StudioTile("Usage & activity", "Chat, search, image, video, VFX and voice usage")
            StudioTile("Services & connections", "Provider status, integrations and service health")
            StudioTile("Audit log & reports", "Review admin changes and export operational reports")
            Text("Security", color = Ink, fontSize = 19.sp, fontWeight = FontWeight.Bold)
            Text(
                "Admin access must be verified by the backend. No master keys or provider secrets are stored in this app.",
                color = Muted,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun StatusCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Backend connection", color = Ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("NOT CONNECTED", color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                "Live user counts, payment records, usage totals and free-access grants will appear after secure backend setup.",
                color = Muted,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun StudioTile(title: String, description: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = Muted, fontSize = 13.sp)
        }
    }
}
