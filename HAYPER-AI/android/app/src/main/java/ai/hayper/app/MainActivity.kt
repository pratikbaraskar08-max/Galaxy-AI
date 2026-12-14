package ai.hayper.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ai.hayper.app.navigation.HayperNavigation
import ai.hayper.app.ui.theme.HayperTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HayperTheme {
                HayperNavigation()
            }
        }
    }
}
