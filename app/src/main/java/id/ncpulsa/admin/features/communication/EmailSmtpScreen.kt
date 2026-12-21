package id.ncpulsa.admin.features.communication

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.data.communication.AdminCommunicationRepository
import id.ncpulsa.admin.data.communication.EmailBridgeStatus
import kotlinx.coroutines.launch

@Composable
internal fun EmailSmtpScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminCommunicationRepository(context) }
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<EmailBridgeStatus?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true
            error = null
            runCatching { repo.emailStatus() }
                .onSuccess { status = it }
                .onFailure { error = it.message ?: "Status email gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CommunicationScreenHeader("Email SMTP", "Mail bridge hosting dan konfigurasi SMTP • hanya baca", loading, ::load)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        status?.let { data ->
            CommunicationInfoCard("Status mail bridge", listOf(
                "Status konfigurasi" to if (data.configured) "Terkonfigurasi" else "Belum dikonfigurasi",
                "Bridge URL" to data.bridgeUrl,
                "Secret bridge" to if (data.secretSaved) "Tersimpan (rahasia)" else "Belum tersimpan"
            ))
            CommunicationInfoCard("Konfigurasi SMTP", listOf(
                "Alamat pengirim" to data.smtpUser,
                "Host" to data.smtpHost,
                "Port" to data.smtpPort.toString(),
                "Enkripsi" to data.encryption,
                "Sumber konfigurasi" to data.configSource
            ), "Password SMTP berada pada file privat hosting. APK tidak membaca, mengubah, atau menampilkan password.")
        } ?: if (!loading && error == null) {
            Text("Belum ada data email.", color = Muted)
        } else {
            Unit
        }
    }
}