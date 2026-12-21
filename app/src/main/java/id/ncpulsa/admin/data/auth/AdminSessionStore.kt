package id.ncpulsa.admin.data.auth

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Stores the admin session cookie encrypted with an Android Keystore AES-GCM key. */
internal class AdminSessionStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("ncpulsa_admin_session", Context.MODE_PRIVATE)

    @Synchronized fun save(cookieValue: String) {
        require(cookieValue.isNotBlank() && cookieValue.length <= 8192)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val payload = cipher.iv + cipher.doFinal(cookieValue.toByteArray(Charsets.UTF_8))
        prefs.edit().putString(SESSION_KEY, Base64.encodeToString(payload, Base64.NO_WRAP)).apply()
    }

    @Synchronized fun read(): String? {
        val encoded = prefs.getString(SESSION_KEY, null) ?: return null
        return try {
            val payload = Base64.decode(encoded, Base64.NO_WRAP)
            require(payload.size > IV_LENGTH)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, payload.copyOfRange(0, IV_LENGTH)))
            cipher.doFinal(payload.copyOfRange(IV_LENGTH, payload.size)).toString(Charsets.UTF_8)
        } catch (_: Exception) {
            // A corrupted ciphertext or invalidated Keystore key must not trap the
            // app in a permanent restore loop. Remove both halves and require login.
            prefs.edit().remove(SESSION_KEY).apply()
            runCatching {
                KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }.deleteEntry(KEY_ALIAS)
            }
            null
        }
    }

    @Synchronized fun clear() { prefs.edit().remove(SESSION_KEY).apply() }

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .setUserAuthenticationRequired(false)
            .build())
        return generator.generateKey()
    }

    private companion object {
        const val ANDROID_KEY_STORE = "AndroidKeyStore"
        const val KEY_ALIAS = "ncpulsa_admin_session_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val SESSION_KEY = "encrypted_np_session"
        const val IV_LENGTH = 12
    }
}
