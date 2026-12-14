package ai.hayper.app.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import io.github.jan.supabase.auth.CodeVerifierCache
import io.github.jan.supabase.auth.SessionManager
import io.github.jan.supabase.auth.user.UserSession
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

private class AndroidEncryptedStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("hayper_secure_auth", Context.MODE_PRIVATE)
    private val alias = "hayper_auth_aes_v1"

    @Synchronized
    fun put(name: String, value: String) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val payload = cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        check(preferences.edit().putString(name, Base64.encodeToString(payload, Base64.NO_WRAP)).commit()) {
            "Could not persist encrypted authentication data"
        }
    }

    @Synchronized
    fun get(name: String): String? {
        val saved = preferences.getString(name, null) ?: return null
        return try {
            val payload = Base64.decode(saved, Base64.NO_WRAP)
            require(payload.size > 12)
            val iv = payload.copyOfRange(0, 12)
            val encrypted = payload.copyOfRange(12, payload.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (_: Exception) {
            preferences.edit().remove(name).commit()
            null
        }
    }

    @Synchronized
    fun remove(name: String) {
        preferences.edit().remove(name).commit()
    }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(alias, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }
}

class EncryptedAuthSessionManager(context: Context) : SessionManager {
    private val store = AndroidEncryptedStore(context)
    private val json = Json { encodeDefaults = true; ignoreUnknownKeys = true }

    override suspend fun saveSession(session: UserSession) {
        store.put("encrypted_session", json.encodeToString(UserSession.serializer(), session))
    }

    override suspend fun loadSession(): UserSession? {
        val value = store.get("encrypted_session") ?: return null
        return try {
            json.decodeFromString(UserSession.serializer(), value)
        } catch (_: Exception) {
            store.remove("encrypted_session")
            null
        }
    }

    override suspend fun deleteSession() {
        store.remove("encrypted_session")
    }
}

class EncryptedAuthCodeVerifierCache(context: Context) : CodeVerifierCache {
    private val store = AndroidEncryptedStore(context)
    override suspend fun saveCodeVerifier(codeVerifier: String) = store.put("encrypted_pkce_verifier", codeVerifier)
    override suspend fun loadCodeVerifier(): String? = store.get("encrypted_pkce_verifier")
    override suspend fun deleteCodeVerifier() = store.remove("encrypted_pkce_verifier")
}
