package id.ncpulsa.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import id.ncpulsa.admin.notifications.AdminNotificationChannels

/** Android entry point; notification permission is requested from notification settings, not at launch. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AdminNotificationChannels.createAll(this)
        setContent { NcPulsaAdminApp() }
    }
}
