package id.ncpulsa.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.google.firebase.messaging.FirebaseMessaging
import id.ncpulsa.admin.notifications.AdminNotificationChannels
import id.ncpulsa.admin.notifications.FcmTokenStore

/**
 * Android entry point only.
 * UI state, login preview, navigation, and design tokens live in dedicated files.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AdminNotificationChannels.createAll(this)
        FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
            FcmTokenStore.save(this, token)
        }
        setContent {
            NcPulsaAdminApp()
        }
    }
}
