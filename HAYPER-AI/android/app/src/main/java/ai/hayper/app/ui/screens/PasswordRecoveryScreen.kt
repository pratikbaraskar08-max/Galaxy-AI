package ai.hayper.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.hayper.app.data.AuthInputValidator

@Composable
fun PasswordRecoveryScreen(
    isLoading: Boolean,
    feedback: String?,
    isError: Boolean,
    onUpdatePassword: (String) -> Unit
) {
    var password by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }
    val valid = AuthInputValidator.isValidPassword(password) &&
        AuthInputValidator.passwordsMatch(password, confirmation)

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF8F7FC)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 26.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Set a new password", fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Text(
                "Choose a strong password for your HAYPER AI account.",
                color = Color(0xFF777386),
                modifier = Modifier.padding(top = 8.dp, bottom = 22.dp)
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("New password (minimum 8 characters)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = confirmation,
                onValueChange = { confirmation = it },
                label = { Text("Confirm new password") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            )
            if (feedback != null) {
                Text(
                    feedback,
                    color = if (isError) Color(0xFFB3261E) else Color(0xFF287A43),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            Button(
                onClick = { onUpdatePassword(password) },
                enabled = !isLoading && valid,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(if (isLoading) "Updating..." else "Update password")
            }
        }
    }
}
