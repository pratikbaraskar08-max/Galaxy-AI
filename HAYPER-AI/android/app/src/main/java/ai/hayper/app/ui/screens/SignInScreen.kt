package ai.hayper.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Muted = Color(0xFF777386)
private val Canvas = Color(0xFFF8F7FC)
private val Ink = Color(0xFF191627)
private val Purple = Color(0xFF6D4AFF)

@Composable
fun SignInScreen(onPreviewDashboard: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var createAccount by remember { mutableStateOf(false) }

    Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(Purple, RoundedCornerShape(25.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = "HAYPER AI",
                    tint = Color.White,
                    modifier = Modifier.size(43.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            Text("HAYPER AI", fontSize = 29.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Your AI workspace", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(36.dp))
            Text(
                if (createAccount) "Create your account" else "Welcome back",
                fontSize = 23.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Sign in securely to continue",
                color = Muted,
                modifier = Modifier.padding(top = 7.dp, bottom = 22.dp)
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email address") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { },
                enabled = false,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (createAccount) "Create account" else "Sign in")
            }
            TextButton(onClick = { createAccount = !createAccount }) {
                Text(if (createAccount) "Already have an account? Sign in" else "Create a new account")
            }
            OutlinedButton(
                onClick = { },
                enabled = false,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.AccountCircle, contentDescription = null)
                Text("Continue with Google", modifier = Modifier.padding(start = 9.dp))
            }
            Text(
                "Real sign-in is not enabled yet. Connect the authentication backend before accepting accounts.",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 15.dp)
            )
            TextButton(
                onClick = onPreviewDashboard,
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Text("Preview dashboard (not signed in)")
            }
        }
    }
}
