package id.ncpulsa.admin.features.administration

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.administration.AdminAdministrationRepository
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.data.administration.DriveAdminStatus
import kotlinx.coroutines.launch

@Composable
internal fun GoogleDriveAdminScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminAdministrationRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<DriveAdminStatus?>(null) }
    var isSuperAdmin by remember { mutableStateOf(false) }
    var clientId by remember { mutableStateOf("") }
    var clientSecret by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var connecting by remember { mutableStateOf(false) }
    var disconnectConfirm by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repo.driveStatus() }.onSuccess {
                status = it
                if (clientId.isBlank()) clientId = it.clientId
            }.onFailure { error = it.message ?: "Status Google Drive gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) {
        runCatching { repo.currentAdminRole() }.onSuccess { isSuperAdmin = it == "Super Admin" }
    }
    LaunchedEffect(repo, reloadSignal) { load() }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        status?.let { data ->
            AdministrationCard("Kredensial Google Drive", listOf(
                "Konfigurasi" to if (data.configured) "Tersimpan" else "Belum diatur",
                "Client Secret" to if (data.secretSaved) "Tersimpan terenkripsi" else "Belum tersimpan",
                "Akun Google" to data.googleEmail,
                "Koneksi Drive" to if (data.connected) "Terhubung" else "Tidak terhubung"
            ), data.message)
            Text("Dokumen KTP dan selfie tetap disimpan di Google Drive. APK tidak memindahkan dokumen ke Cloudflare R2. Proses izin dibuka di browser tanpa membagikan cookie sesi admin.", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
        }
        if (isSuperAdmin) {
            OutlinedTextField(clientId, { clientId = it }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Google OAuth Web Client ID") }, singleLine = true)
            OutlinedTextField(clientSecret, { if (it.length <= 512) clientSecret = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("Client Secret baru (kosong = tetap)") },
                visualTransformation = PasswordVisualTransformation(), singleLine = true)
            Button(enabled = !saving && clientId.contains(".apps.googleusercontent.com") &&
                ((status?.secretSaved == true && clientId == status?.clientId && clientSecret.isBlank()) || clientSecret.length in 10..512),
                onClick = {
                    scope.launch {
                        saving = true; error = null
                        runCatching { repo.updateDriveConfig(clientId, clientSecret) }.onSuccess {
                            clientSecret = ""; message = it; load()
                        }.onFailure { error = it.message ?: "Kredensial Google Drive gagal disimpan." }
                        saving = false
                    }
                }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (saving) "Menyimpan..." else "Simpan Kredensial Drive", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }

            Button(enabled = !saving && !connecting && status?.configured == true,
                onClick = {
                    scope.launch {
                        connecting = true; error = null; message = null
                        runCatching {
                            val authorizationUrl = repo.startDriveOAuth()
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(authorizationUrl)))
                        }.onSuccess {
                            message = "Browser Google dibuka. Selesaikan izin, lalu kembali ke aplikasi dan periksa status koneksi."
                        }.onFailure {
                            error = it.message ?: "Halaman otorisasi Google gagal dibuka."
                        }
                        connecting = false
                    }
                }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text(if (connecting) "Menyiapkan Google..." else if (status?.connected == true) "Hubungkan Ulang Akun Google" else "Hubungkan Akun Google", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            OutlinedButton(enabled = !loading && !connecting, onClick = ::load, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                Text("Cek Drive", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            if (status?.connected == true) {
                OutlinedButton(enabled = !saving, onClick = { disconnectConfirm = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text("Putuskan Akun Google", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
        } else Text("Pengaturan Google Drive hanya tersedia untuk Super Admin.", fontSize = 11.sp)
    }

    if (disconnectConfirm) AlertDialog(
        onDismissRequest = { if (!saving) disconnectConfirm = false },
        title = { Text("Putuskan Google Drive?") },
        text = { Text("Koneksi akun Google akan dilepas dari NcPulsa. File yang sudah ada di Google Drive tidak dihapus dan tidak dipindahkan.") },
        confirmButton = {
            Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = {
                scope.launch {
                    saving = true
                    runCatching { repo.disconnectDrive() }.onSuccess {
                        message = it; disconnectConfirm = false; load()
                    }.onFailure { error = it.message ?: "Google Drive gagal diputuskan." }
                    saving = false
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("Putuskan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        },
        dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = { disconnectConfirm = false }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
    )
}
