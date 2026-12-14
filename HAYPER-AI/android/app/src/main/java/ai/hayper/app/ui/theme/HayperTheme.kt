package ai.hayper.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HayperPurple = Color(0xFF6D4AFF)
private val HayperInk = Color(0xFF191627)
private val HayperCanvas = Color(0xFFF8F7FC)

private val HayperLightColorScheme = lightColorScheme(
    primary = HayperPurple,
    onPrimary = Color.White,
    background = HayperCanvas,
    onBackground = HayperInk,
    surface = Color.White,
    onSurface = HayperInk,
    secondary = Color(0xFF8B78F5),
    onSecondary = Color.White
)

@Composable
fun HayperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HayperLightColorScheme,
        content = content
    )
}
