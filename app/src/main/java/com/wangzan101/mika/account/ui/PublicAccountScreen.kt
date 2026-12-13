package com.wangzan101.mika.account.ui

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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wangzan101.mika.account.HayperAuthDefaults

private val HayperPurple = Color(0xFF8B43D6)
private val HayperInk = Color(0xFF21172B)
private val HayperMuted = Color(0xFF756C7D)
private val HayperCanvas = Color(0xFFF8F6FB)

/**
 * Public account entry screen. Authentication callbacks are deliberately not faked:
 * connect them to the verified backend before enabling sign-in or account creation.
 */
@Composable
fun PublicAccountScreen(
    onContinueAsGuest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = HayperCanvas) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text("H", color = HayperPurple, fontSize = 54.sp, fontWeight = FontWeight.Black)
            Text("HAYPER AI", color = HayperInk, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Your AI workspace, in your language.",
                color = HayperMuted,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(30.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Welcome", color = HayperInk, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Log in or create an account to sync your chats and settings.",
                        color = HayperMuted,
                        fontSize = 13.sp,
                    )
                    Button(
                        onClick = { },
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Continue with Google")
                    }
                    OutlinedButton(
                        onClick = { },
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Sign up")
                    }
                    OutlinedButton(
                        onClick = { },
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Log in")
                    }
                    val authConfiguration = HayperAuthDefaults.configuration
                    Text(
                        if (authConfiguration.isReady) {
                            "Backend configured. Google sign-in is ready for the final verified sign-in integration."
                        } else if (authConfiguration.backendBaseUrl.startsWith("https://")) {
                            "HAYPER AI backend is configured. Google sign-in is waiting for the OAuth Web Client ID."
                        } else {
                            "Account sign-in is not active yet. The following setup items are still required:"
                        },
                        color = HayperMuted,
                        fontSize = 11.sp,
                    )
                    if (!authConfiguration.isReady) {
                        authConfiguration.missingRequirements().forEach { requirement ->
                            Text(
                                "• $requirement",
                                color = HayperMuted,
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            OutlinedButton(onClick = onContinueAsGuest, modifier = Modifier.fillMaxWidth()) {
                Text("Continue as guest")
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "You can use the app without creating an account. Guest data stays on this device.",
                color = HayperMuted,
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}
