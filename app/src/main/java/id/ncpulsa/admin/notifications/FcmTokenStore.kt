package id.ncpulsa.admin.notifications

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Keeps FCM registration data encrypted with an Android Keystore AES-GCM key.
 * A failed server-side revoke is retained separately so a later authenticated
 * session can retry without losing the token when a new token is registered.
 */
internal object FcmTokenStore {
    private const val PREFS = "ncpulsa_fcm"
    private const val TOKEN_KEY = "encrypted_registration_token"
    private const val PENDING_REVOKE_KEY = "encrypted_pending_revoke_token"
    private const val KEY_ALIAS = "ncpulsa_admin_fcm_v1"
    private const val ANDROID_KEY_STORE = "AndroidKeyStore"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_LENGTH = 12

    @Synchronized fun save(context: Context, token: String) {
        requireValid(token)
        val prefs = preferences(context)
        val legacy = prefs.getString("registration_token", null)
        write(context, TOKEN_KEY, token)
        if (!legacy.isNullOrBlank() && legacy != token && runCatching { requireValid(legacy) }.isSuccess) {
            // Queue the old registration for revocation instead of silently orphaning it.
            savePendingRevoke(context, legacy)
        }
        prefs.edit().remove("registration_token").apply()
    }

    @Synchronized
    fun read(context: Context): String? {
        readValue(context, TOKEN_KEY)?.let { token ->
            return token.takeIf { runCatching { requireValid(it) }.isSuccess }
        }
        // One-time migration from the previous private-but-unencrypted preference key.
        val prefs = preferences(context)
        val legacy = prefs.getString("registration_token", null) ?: return null
        return runCatching {
            requireValid(legacy)
            write(context, TOKEN_KEY, legacy)
            prefs.edit().remove("registration_token").apply()
            legacy
        }.getOrElse {
            prefs.edit().remove("registration_token").apply()
            null
        }
    }

    @Synchronized fun savePendingRevoke(context: Context, token: String) {
        requireValid(token)
        val pending = readPendingRevokes(context)
        if (token !in pending) write(context, PENDING_REVOKE_KEY, (pending + token).joinToString("\n"))
    }

    @Synchronized
    fun readPendingRevokes(context: Context): List<String> =
        readValue(context, PENDING_REVOKE_KEY).orEmpty()
            .split('\n')
            .filter { it.isNotBlank() && runCatching { requireValid(it) }.isSuccess }

    @Synchronized
    fun clearPendingRevoke(context: Context, token: String) {
        val remaining = readPendingRevokes(context).filterNot { it == token }
        if (remaining.isEmpty()) remove(context, PENDING_REVOKE_KEY)
        else write(context, PENDING_REVOKE_KEY, remaining.joinToString("\n"))
    }

    @Synchronized fun clear(context: Context) = remove(context, TOKEN_KEY)

    private fun requireValid(token: String) {
        require(token.length in 100..4096 && !token.any(Char::isWhitespace))
    }

    private fun write(context: Context, key: String, value: String) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val payload = cipher.iv + cipher.doFinal(value.toByteArray(Charsets.UTF_8))
        preferences(context).edit().putString(key, Base64.encodeToString(payload, Base64.NO_WRAP)).apply()
    }

    private fun readValue(context: Context, key: String): String? {
        val encoded = preferences(context).getString(key, null) ?: return null
        return try {
            val payload = Base64.decode(encoded, Base64.NO_WRAP)
            require(payload.size > IV_LENGTH)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, payload.copyOfRange(0, IV_LENGTH)))
            cipher.doFinal(payload.copyOfRange(IV_LENGTH, payload.size)).toString(Charsets.UTF_8)
        } catch (_: Exception) {
            // Corrupt or invalidated ciphertext must not crash login/logout.
            remove(context, key)
            null
        }
    }

    private fun remove(context: Context, key: String) { preferences(context).edit().remove(key).apply() }

    private fun preferences(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEY_STORE).apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEY_STORE)
        generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .setUserAuthenticationRequired(false)
            .build())
        return generator.generateKey()
    }
}
