package com.wangzan101.mika.account.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.foundation.Image
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wangzan101.mika.account.HayperAuthDefaults
import com.wangzan101.mika.R
import com.wangzan101.mika.ui.components.ButtonKind
import com.wangzan101.mika.ui.components.MikaButton
import com.wangzan101.mika.ui.components.MikaTextField
import com.wangzan101.mika.account.HayperEmailSession
import kotlinx.coroutines.launch

private val HayperPurple = Color(0xFF8B43D6)
private val HayperInk = Color(0xFF21172B)
private val HayperMuted = Color(0xFF756C7D)
private val HayperCanvas = Color(0xFFF8F6FB)

private fun otpErrorMessage(error: Exception): String {
    val detail = error.message.orEmpty()
    val normalized = detail.lowercase()
    return when {
        "429" in normalized || "rate limit" in normalized || "too many" in normalized ->
            "Email limit reached. Please wait before requesting another code; repeated requests can extend the wait."
        "invalid" in normalized || "expired" in normalized || "token" in normalized || "otp" in normalized ->
            "Code not accepted or expired. Check that the email contains a 6-digit code. If it contains a sign-in link, the Supabase Magic Link template must use {{ .Token }}."
        detail.isNotBlank() -> detail
        else -> "Email sign-in could not be completed. Please try again later."
    }
}

/**
 * Passwordless email OTP entry. A session is returned only after Supabase verifies the code.
 */
@Composable
fun PublicAccountScreen(
    onContinueAsGuest: () -> Unit,
    onAuthenticated: (HayperEmailSession) -> Unit,
    modifier: Modifier = Modifier,
) {
    var email by remember { mutableStateOf("") }
    var code by remember { mutableStateOf("") }
    var codeSent by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val otpReady = HayperAuthDefaults.configuration.emailOtpReady
    Surface(modifier = modifier.fillMaxSize(), color = HayperCanvas) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 26.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.hayper_ai_logo_mark),
                contentDescription = "HAYPER AI purple robot logo",
                modifier = Modifier.size(88.dp),
            )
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
                    MikaTextField(
                        value = email,
                        onValueChange = { email = it; message = null },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !busy && !codeSent,
                        singleLine = true,
                        label = { Text("Email address") },
                        placeholder = { Text("you@gmail.com") },
                    )
                    if (codeSent) {
                        MikaTextField(
                            value = code,
                            onValueChange = { code = it.filter(Char::isDigit).take(6); message = null },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !busy,
                            singleLine = true,
                            label = { Text("6-digit email code") },
                        )
                    }
                    MikaButton(
                        text = if (busy) "Please wait..." else if (codeSent) "Verify code and continue" else "Send email code",
                        onClick = {
                            message = null
                            busy = true
                            scope.launch {
                                try {
                                    if (!codeSent) {
                                        HayperAuthDefaults.emailOtpClient.sendCode(email)
                                        codeSent = true
                                        message = "Code sent. Check your inbox and spam folder."
                                    } else {
                                        onAuthenticated(HayperAuthDefaults.emailOtpClient.verifyCode(email, code))
                                    }
                                } catch (error: Exception) {
                                    message = otpErrorMessage(error)
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = otpReady && !busy && if (codeSent) code.length == 6 else email.contains("@"),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (codeSent) {
                        MikaButton(
                            text = "Change email address",
                            onClick = { codeSent = false; code = ""; message = null },
                            enabled = !busy,
                            kind = ButtonKind.Secondary,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    message?.let {
                        Text(it, color = if (it.startsWith("Code sent")) HayperPurple else HayperMuted, fontSize = 12.sp)
                    }
                    if (!otpReady) {
                        Text("Email sign-in needs a Supabase HTTPS URL and publishable key.", color = HayperMuted, fontSize = 11.sp)
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            MikaButton(
                text = "Continue as guest",
                onClick = onContinueAsGuest,
                modifier = Modifier.fillMaxWidth(),
                kind = ButtonKind.Secondary,
            )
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
