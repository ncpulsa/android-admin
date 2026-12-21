package id.ncpulsa.admin.features.administration

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.administration.AdminAdministrationRepository
import id.ncpulsa.admin.data.administration.DriveAdminStatus
import kotlinx.coroutines.launch

@Composable
internal fun GoogleDriveAdminScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminAdministrationRepository(context) }
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<DriveAdminStatus?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true
            error = null
            runCatching { repo.driveStatus() }
                .onSuccess { status = it }
                .onFailure { error = it.message ?: "Status Google Drive gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AdministrationHeader("Google Drive", "Status koneksi Drive • pemeriksaan menghubungi Google", loading, ::load)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        status?.let { data ->
            AdministrationCard("Kredensial Google Drive", listOf(
                "Konfigurasi" to if (data.configured) "Tersimpan" else "Belum diatur",
                "Client Secret" to if (data.secretSaved) "Tersimpan terenkripsi" else "Belum tersimpan",
                "Akun Google" to data.googleEmail,
                "Koneksi Drive" to if (data.connected) "Terhubung" else "Tidak terhubung"
            ), data.message)
            Text("Dokumen KTP dan selfie tetap disimpan di Google Drive. APK ini tidak memindahkan dokumen ke Cloudflare R2.", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
        } ?: if (!loading && error == null) {
            Text("Status belum tersedia.", fontSize = 11.sp)
        } else {
            Unit
        }
    }
}