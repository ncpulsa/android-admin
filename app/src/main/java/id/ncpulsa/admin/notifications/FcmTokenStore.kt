package id.ncpulsa.admin.notifications

import android.content.Context

/**
 * Keeps the current FCM registration token in private app storage for later
 * API registration. This store never transmits or logs the token.
 */
internal object FcmTokenStore {
    private const val PREFS = "ncpulsa_fcm"
    private const val TOKEN_KEY = "registration_token"

    fun save(context: Context, token: String) {
        require(token.length in 100..4096 && !token.any(Char::isWhitespace))
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(TOKEN_KEY, token)
            .apply()
    }

    fun read(context: Context): String? =
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(TOKEN_KEY, null)

    fun clear(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(TOKEN_KEY)
            .apply()
    }
}
