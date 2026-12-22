package id.ncpulsa.admin.features.communication

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.data.communication.AdminCommunicationRepository
import id.ncpulsa.admin.data.communication.EmailBridgeStatus
import kotlinx.coroutines.launch

@Composable
internal fun EmailSmtpScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminCommunicationRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<EmailBridgeStatus?>(null) }
    var isSuperAdmin by remember { mutableStateOf(false) }
    var secret by remember { mutableStateOf("") }
    var testTo by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repo.emailStatus() }.onSuccess { status = it }
                .onFailure { error = it.message ?: "Status email gagal dimuat." }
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
        }
        if (isSuperAdmin) {
            Text("Secret bridge baru (minimal 32 karakter). Kosongkan bila tidak ingin mengubah secret.", color = Muted, fontSize = 11.sp)
            OutlinedTextField(secret, { if (it.length <= 512) secret = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("NCPULSA_MAIL_SECRET") },
                visualTransformation = PasswordVisualTransformation(), singleLine = true)
            Button(enabled = !saving && secret.length >= 32,
                onClick = {
                    scope.launch {
                        saving = true; error = null
                        runCatching { repo.updateEmailBridge(secret) }.onSuccess {
                            secret = ""; message = "Konfigurasi email berhasil disimpan terenkripsi."; load()
                        }.onFailure { error = it.message ?: "Konfigurasi email gagal disimpan." }
                        saving = false
                    }
                }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (saving) "Menyimpan..." else "Simpan Secret Bridge") }
            Divider()
            OutlinedTextField(testTo, { testTo = it.trim() }, modifier = Modifier.fillMaxWidth(),
                label = { Text("Email tujuan tes") }, singleLine = true)
            OutlinedButton(enabled = !testing && status?.configured == true && testTo.contains("@"),
                onClick = {
                    scope.launch {
                        testing = true; error = null
                        runCatching { repo.testEmail(testTo) }.onSuccess { message = it }
                            .onFailure { error = it.message ?: "Tes email gagal." }
                        testing = false
                    }
                }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (testing) "Mengirim..." else "Kirim Email Tes") }
        } else {
            Text("Perubahan konfigurasi dan tes email hanya tersedia untuk Super Admin.", color = Muted, fontSize = 11.sp)
        }
    }
}
