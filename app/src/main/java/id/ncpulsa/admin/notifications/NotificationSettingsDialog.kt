package id.ncpulsa.admin

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import id.ncpulsa.admin.notifications.AdminNotificationChannels

@Composable
internal fun NotificationSettingsDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val permissionRequired = Build.VERSION.SDK_INT >= 33
    val permissionGranted = !permissionRequired ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { /* Permission state is refreshed when the dialog is reopened. */ }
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
                        "Izinkan notifikasi agar pemberitahuan deposit, transaksi, chat, verifikasi, dan keamanan dapat ditampilkan."
                    }
                )
                Text("Kategori yang disiapkan:")
                Text("• Deposit masuk dan perubahan status")
                Text("• Transaksi berhasil, gagal, atau tertunda")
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Izinkan notifikasi")
                    }
                }
                OutlinedButton(
                    onClick = {
                        AdminNotificationChannels.createAll(context)
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Buka pengaturan notifikasi Android")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}
