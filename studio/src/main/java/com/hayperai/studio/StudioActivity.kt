package com.hayperai.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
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
                StudioLoginScreen()
            }
        }
    }
}

@Composable
private fun StudioLoginScreen() {
    Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("HAYPER AI STUDIO", color = Purple, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(14.dp))
            Text("Owner sign in", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Use your Google account to enter the private management app.",
                color = Muted,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(24.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text("Google account", color = Ink, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Button(
                        onClick = { },
                        enabled = false,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Continue with Google")
                    }
                    Text(
                        "Google sign-in is not active yet. It needs the Google OAuth configuration and secure backend token verification before it can safely sign you in.",
                        color = Muted,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(Modifier.height(18.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0E8FA)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Setup status: Not connected", color = Ink, fontWeight = FontWeight.Bold)
                    Text("Before Studio can open its real admin dashboard:", color = Muted, fontSize = 12.sp)
                    Text("• Deploy the secure HTTPS backend", color = Muted, fontSize = 12.sp)
                    Text("• Configure the separate Studio Google OAuth client", color = Muted, fontSize = 12.sp)
                    Text("• Verify and assign the owner admin role on the server", color = Muted, fontSize = 12.sp)
                    Text("• Connect live admin APIs and verify access controls", color = Muted, fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "No sample users, payments, or usage figures are shown as real data. Gmail sign-in alone does not grant admin access; the backend must verify the approved owner account and Studio admin role.",
                color = Muted,
                fontSize = 12.sp
            )
        }
    }
}
