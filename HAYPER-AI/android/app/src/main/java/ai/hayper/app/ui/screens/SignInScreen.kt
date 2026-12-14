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
import androidx.compose.material3.Button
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
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.hayper.app.R
import ai.hayper.app.data.AuthInputValidator

private val Muted = Color(0xFF777386)
private val Canvas = Color(0xFFF8F7FC)
private val Ink = Color(0xFF191627)
private val Purple = Color(0xFF6D4AFF)

@Composable
fun SignInScreen(
    isLoading: Boolean,
    feedback: String?,
    isError: Boolean,
    onSignIn: (String, String) -> Unit,
    onSignUp: (String, String) -> Unit,
    onForgotPassword: (String) -> Unit,
    onGoogleSignIn: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    var createAccount by remember { mutableStateOf(false) }
    val validEmail = AuthInputValidator.isValidEmail(email)
    val validPassword = AuthInputValidator.isValidPassword(password) &&
        (!createAccount || AuthInputValidator.passwordsMatch(password, confirmation))

    Surface(modifier = Modifier.fillMaxSize(), color = Canvas) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(104.dp).background(Color(0xFF080513), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_hayper_mark),
                    contentDescription = "HAYPER AI logo",
                    modifier = Modifier.size(92.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text("HAYPER AI", fontSize = 29.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Your AI workspace, in your language.", color = Muted, fontSize = 14.sp)
            Spacer(Modifier.height(30.dp))
            Text(if (createAccount) "Create your account" else "Welcome back", fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
            Text("Sign in securely to continue", color = Muted, modifier = Modifier.padding(top = 7.dp, bottom = 22.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it.trimStart() },
                label = { Text("Email address") },
                singleLine = true,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password (minimum 8 characters)") },
                singleLine = true,
                enabled = !isLoading,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
            if (createAccount) {
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = confirmation,
                    onValueChange = { confirmation = it },
                    label = { Text("Confirm password") },
                    singleLine = true,
                    enabled = !isLoading,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (feedback != null) {
                Text(
                    feedback,
                    color = if (isError) Color(0xFFB3261E) else Color(0xFF287A43),
                    fontSize = 12.sp,
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { if (createAccount) onSignUp(email.trim(), password) else onSignIn(email.trim(), password) },
                enabled = !isLoading && validEmail && validPassword,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (isLoading) "Please wait..." else if (createAccount) "Create account" else "Sign in")
            }
            TextButton(onClick = {
                createAccount = !createAccount
                confirmation = ""
            }, enabled = !isLoading) {
                Text(if (createAccount) "Already have an account? Sign in" else "Create a new account")
            }
            if (!createAccount) {
                TextButton(onClick = { onForgotPassword(email.trim()) }, enabled = !isLoading && validEmail) {
                    Text("Forgot password?")
                }
            }
            OutlinedButton(
                onClick = onGoogleSignIn,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (isLoading) "Please wait..." else "Continue with Google")
            }
            Text(
                "Google sign-in opens Google's official consent page. Provider setup is required in Supabase.",
                color = Muted,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}
