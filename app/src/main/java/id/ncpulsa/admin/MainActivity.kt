package id.ncpulsa.admin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import id.ncpulsa.admin.notifications.AdminNotificationChannels

/** Android entry point; notification permission is requested from notification settings, not at launch. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Match Android status bar with NcPulsa teal and keep system icons (time,
        // battery, Wi-Fi and signal) light for clear contrast.
        window.statusBarColor = android.graphics.Color.rgb(23, 162, 184)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            window.decorView.systemUiVisibility and android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        AdminNotificationChannels.createAll(this)
        setContent { NcPulsaAdminApp() }
    }
}
