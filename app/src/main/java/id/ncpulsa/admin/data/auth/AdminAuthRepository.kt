package id.ncpulsa.admin.data.auth

import android.content.Context
import com.google.firebase.messaging.FirebaseMessaging
import id.ncpulsa.admin.data.network.AdminApiClient
import id.ncpulsa.admin.data.network.AdminIdentity
import id.ncpulsa.admin.notifications.FcmTokenStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/** Coordinates admin session lifecycle and best-effort FCM device registration. */
internal class AdminAuthRepository(context: Context) {
    private val appContext = context.applicationContext
    private val sessionStore = AdminSessionStore(appContext)
    private val api = AdminApiClient(sessionStore)

    suspend fun login(username: String, password: String): AdminIdentity {
        return withContext(Dispatchers.IO) { api.login(username, password) }
    }

    suspend fun restoreSession(): AdminIdentity? {
        if (sessionStore.read().isNullOrBlank()) return null
        // A 401 clears the invalid session in AdminApiClient. Network/server errors
        // are allowed to propagate so the UI can offer retry instead of false logout.
        return withContext(Dispatchers.IO) { api.currentAdmin() }
    }

    suspend fun logout() {
        val token = FcmTokenStore.read(appContext)
        val revoked = withContext(Dispatchers.IO) { api.logout(token) }
        if (revoked || token.isNullOrBlank()) {
            FcmTokenStore.clear(appContext)
            FcmTokenStore.clearPendingRevoke(appContext)
        } else {
            // Preserve the token for a retry after the next successful login.
            FcmTokenStore.savePendingRevoke(appContext, token)
            FcmTokenStore.clear(appContext)
        }
    }

    suspend fun registerCurrentDevice() {
        if (sessionStore.read().isNullOrBlank()) return
        try {
            // Retry any previous server-side revoke before registering the current token.
            val pendingRevoke = FcmTokenStore.readPendingRevoke(appContext)
            if (!pendingRevoke.isNullOrBlank()) {
                val revoked = try {
                    withContext(Dispatchers.IO) { api.revokePushToken(pendingRevoke) }
                    true
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    false
                }
                if (revoked) FcmTokenStore.clearPendingRevoke(appContext)
            }
            val token = FirebaseMessaging.getInstance().token.await()
            FcmTokenStore.save(appContext, token)
            withContext(Dispatchers.IO) { api.registerPushToken(token) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            // Push registration is best-effort; it must not block login or session restore.
        }
    }
}
