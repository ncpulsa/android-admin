package id.ncpulsa.admin

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import id.ncpulsa.admin.notifications.AdminNotificationChannels

@Composable
internal fun NotificationSettingsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val permissionRequired = Build.VERSION.SDK_INT >= 33
    var permissionGranted by remember {
        mutableStateOf(
            !permissionRequired ||
                context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> permissionGranted = granted }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pengaturan Notifikasi") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    if (permissionGranted) {
                        "Izin notifikasi aplikasi sudah aktif. Atur kategori dan prioritas melalui pengaturan Android."
                    } else {
                        "Izinkan notifikasi agar pemberitahuan deposit, chat, verifikasi, dan keamanan dapat ditampilkan."
                    }
                )
                Text("Kategori yang disiapkan:")
                Text("• Deposit masuk dan perubahan status")
                Text("• Pesan chat baru")
                Text("• Verifikasi identitas")
                Text("• Peringatan keamanan")
                if (!permissionGranted) {
                    Button(
                        onClick = {
                            if (permissionRequired) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text("Izinkan notifikasi", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
                OutlinedButton(
                    onClick = {
                        AdminNotificationChannels.createAll(context)
                        val intent = if (Build.VERSION.SDK_INT >= 26) {
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            }
                        } else {
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.parse("package:${context.packageName}")
                            )
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Buka pengaturan notifikasi Android", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
        },
        confirmButton = {
            TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onDismiss) { Text("Tutup", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        }
    )
}
