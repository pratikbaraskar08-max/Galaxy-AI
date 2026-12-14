package ai.hayper.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ai.hayper.app.data.HayperSupabase
import ai.hayper.app.navigation.HayperNavigation
import ai.hayper.app.ui.theme.HayperTheme
import io.github.jan.supabase.auth.handleDeeplinks

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        HayperSupabase.client(applicationContext).handleDeeplinks(intent)
        setContent {
            HayperTheme {
                HayperNavigation()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        HayperSupabase.client(applicationContext).handleDeeplinks(intent)
    }
}
