package ai.hayper.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

object AuthFlowEvents {
    private const val PREFERENCES = "hayper_auth_flow"
    private const val RECOVERY_PENDING = "password_recovery_pending"

    private val mutablePasswordRecoveryPending = MutableStateFlow(false)
    val passwordRecoveryPending = mutablePasswordRecoveryPending.asStateFlow()

    fun initialize(context: Context) {
        mutablePasswordRecoveryPending.value = preferences(context).getBoolean(RECOVERY_PENDING, false)
    }

    fun markPasswordRecovery(context: Context) {
        preferences(context).edit().putBoolean(RECOVERY_PENDING, true).commit()
        mutablePasswordRecoveryPending.value = true
    }

    fun clearPasswordRecovery(context: Context) {
        preferences(context).edit().remove(RECOVERY_PENDING).commit()
        mutablePasswordRecoveryPending.value = false
    }

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
}
