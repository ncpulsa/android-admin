package id.ncpulsa.admin.features.communication

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.data.communication.AdminCommunicationRepository
import id.ncpulsa.admin.data.communication.CustomerServiceStatus
import id.ncpulsa.admin.data.communication.WhatsAppGatewayStatus
import kotlinx.coroutines.launch

@Composable
internal fun WhatsAppCsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminCommunicationRepository(context) }
    val scope = rememberCoroutineScope()
    var gateway by remember { mutableStateOf<WhatsAppGatewayStatus?>(null) }
    var cs by remember { mutableStateOf<CustomerServiceStatus?>(null) }
    var number by remember { mutableStateOf("") }
    var gatewayUrl by remember { mutableStateOf("") }
    var gatewaySecret by remember { mutableStateOf("") }
    var gatewayRuntime by remember { mutableStateOf("") }
    var isSuperAdmin by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repo.gatewayStatus() to repo.customerService() }.onSuccess {
                gateway = it.first; cs = it.second; number = it.second.number; gatewayUrl = it.first.gatewayUrl
            }.onFailure { error = it.message ?: "Status WhatsApp gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) {
        runCatching { repo.currentAdminRole() }.onSuccess { isSuperAdmin = it == "Super Admin" }
        load()
    }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        CommunicationScreenHeader("WhatsApp CS", "Gateway, koneksi WhatsApp, dan nomor Customer Service", loading, ::load)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        gateway?.let { data ->
            CommunicationInfoCard("WhatsApp Gateway", listOf(
                "Konfigurasi" to if (data.configured) "Tersimpan" else "Belum dikonfigurasi",
                "Gateway URL" to data.gatewayUrl,
                "Secret" to if (data.secretSaved) "Tersimpan (rahasia)" else "Belum tersimpan"
            ), "Secret tidak ditampilkan kembali. Gunakan secret baru hanya bila memang ingin menggantinya.")
            if (isSuperAdmin) {
                OutlinedTextField(gatewayUrl, { gatewayUrl = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("URL Gateway HTTPS") }, singleLine = true)
                OutlinedTextField(gatewaySecret, { gatewaySecret = it }, modifier = Modifier.fillMaxWidth(),
                    label = { Text("Secret Gateway baru (minimal 32 karakter)") },
                    visualTransformation = PasswordVisualTransformation(), singleLine = true)
                Button(enabled = !saving && gatewayUrl.matches(Regex("^https://[^/]+/?$")) && ((data.configured && gatewaySecret.isBlank()) || gatewaySecret.length in 32..512),
                    onClick = {
                        scope.launch {
                            saving = true; error = null
                            runCatching { repo.updateGateway(gatewayUrl, gatewaySecret) }.onSuccess {
                                gatewaySecret = ""; message = "Konfigurasi Gateway tersimpan terenkripsi."; load()
                            }.onFailure { error = it.message ?: "Konfigurasi Gateway gagal disimpan." }
                            saving = false
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text(if (saving) "Menyimpan..." else "Simpan Konfigurasi Gateway") }
                OutlinedButton(enabled = !saving && data.configured, onClick = {
                    scope.launch {
                        saving = true
                        runCatching { repo.testGateway() }.onSuccess { gatewayRuntime = it; message = it; load() }
                            .onFailure { error = it.message ?: "Tes Gateway gagal." }
                        saving = false
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Tes Koneksi Gateway") }
                OutlinedButton(enabled = !saving && data.configured, onClick = {
                    scope.launch {
                        saving = true
                        runCatching { repo.connectGateway() }.onSuccess { gatewayRuntime = it; message = "Perintah koneksi: " + it; load() }
                            .onFailure { error = it.message ?: "Perintah koneksi gagal." }
                        saving = false
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Hubungkan WhatsApp") }
                OutlinedButton(enabled = !saving && data.configured, onClick = {
                    scope.launch {
                        saving = true
                        runCatching { repo.disconnectGateway() }.onSuccess { gatewayRuntime = it; message = "Perintah putus koneksi: " + it; load() }
                            .onFailure { error = it.message ?: "Perintah putus koneksi gagal." }
                        saving = false
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Putuskan WhatsApp") }
                if (gatewayRuntime.isNotBlank()) Text("Respons Gateway: " + gatewayRuntime, fontSize = 10.sp, color = Muted)
            } else Text("Pengaturan Gateway hanya tersedia untuk Super Admin.", color = Muted, fontSize = 11.sp)
        }
        cs?.let { data ->
            CommunicationInfoCard("Nomor Customer Service", listOf(
                "Nomor WhatsApp" to data.number.ifBlank { "Belum diatur" },
                "Status format APK" to if (data.number.startsWith("62") && data.number.length in 10..15) "Sesuai format" else "Perlu pemeriksaan"
            ), "Nomor ini untuk kontak Customer Service, terpisah dari provider pengirim OTP.")
            if (isSuperAdmin) {
                OutlinedTextField(number, { number = it.filter(Char::isDigit).take(15) },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Nomor WhatsApp (kode negara 62)") }, singleLine = true)
                Button(enabled = !saving && number.matches(Regex("62[0-9]{8,13}")),
                    onClick = {
                        scope.launch {
                            saving = true; error = null
                            runCatching { repo.updateCustomerService(number) }.onSuccess {
                                message = "Nomor Customer Service berhasil diperbarui."; load()
                            }.onFailure { error = it.message ?: "Nomor Customer Service gagal disimpan." }
                            saving = false
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Simpan Nomor CS") }
            }
        }
        if (gateway == null && cs == null && !loading && error == null) Text("Belum ada data WhatsApp.", color = Muted)
    }
}
