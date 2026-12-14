package ai.hayper.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import ai.hayper.app.data.AuthFlowEvents
import ai.hayper.app.data.HayperSupabase
import ai.hayper.app.navigation.HayperNavigation
import ai.hayper.app.ui.theme.HayperTheme
import io.github.jan.supabase.auth.handleDeeplinks

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AuthFlowEvents.initialize(applicationContext)
        processAuthIntent(intent)
        setContent {
            HayperTheme {
                HayperNavigation()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        processAuthIntent(intent)
    }

    private fun processAuthIntent(intent: Intent?) {
        if (intent?.data?.getQueryParameter("mode") == "recovery") {
            AuthFlowEvents.markPasswordRecovery(applicationContext)
        }
        HayperSupabase.client(applicationContext).handleDeeplinks(intent ?: return)
    }
}
