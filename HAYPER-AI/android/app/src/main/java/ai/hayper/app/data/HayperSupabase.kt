package ai.hayper.app.data

import android.content.Context
import ai.hayper.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.FlowType
import io.github.jan.supabase.createSupabaseClient

object HayperSupabase {
    @Volatile private var instance: SupabaseClient? = null

    fun client(context: Context): SupabaseClient = instance ?: synchronized(this) {
        instance ?: createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Auth) {
                flowType = FlowType.PKCE
                scheme = "hayper"
                host = "auth"
                sessionManager = EncryptedAuthSessionManager(context.applicationContext)
                codeVerifierCache = EncryptedAuthCodeVerifierCache(context.applicationContext)
            }
        }.also { instance = it }
    }

    const val REDIRECT_URL = "hayper://auth"
    const val PASSWORD_RECOVERY_REDIRECT_URL = "hayper://auth?mode=recovery"
}
