package id.ncpulsa.admin.features.communication

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.data.communication.AdminCommunicationRepository
import kotlinx.coroutines.launch

@Composable
internal fun WhatsAppCsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminCommunicationRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var number by remember { mutableStateOf("") }
    var isSuperAdmin by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true
            error = null
            runCatching { repo.customerService() }.onSuccess { number = it.number }
                .onFailure { error = it.message ?: "Nomor WhatsApp CS gagal dimuat." }
            loading = false
        }
    }

    LaunchedEffect(repo) {
        runCatching { repo.currentAdminRole() }.onSuccess { isSuperAdmin = it == "Super Admin" }
    }
    LaunchedEffect(repo, reloadSignal) { load() }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp) }
        CommunicationInfoCard(
            "Kontak Customer Service",
            listOf(
                "Nomor WhatsApp" to number.ifBlank { "Belum diatur" },
                "Status" to if (number.matches(Regex("62[0-9]{8,13}"))) "Aktif / format sesuai" else "Belum dikonfigurasi"
            ),
            "Nomor ini hanya untuk dihubungi pelanggan. Pengaturan Gateway WhatsApp sudah dihentikan dan tidak digunakan."
        )
        if (isSuperAdmin) {
            OutlinedTextField(
                value = number,
                onValueChange = { number = it.filter(Char::isDigit).take(15) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nomor WhatsApp CS (kode negara 62)") },
                singleLine = true
            )
            Button(
                enabled = !saving && number.matches(Regex("62[0-9]{8,13}")),
                onClick = {
                    scope.launch {
                        saving = true
                        error = null
                        runCatching { repo.updateCustomerService(number) }.onSuccess {
                            message = "Nomor Customer Service berhasil diperbarui."
                            load()
                        }.onFailure { error = it.message ?: "Nomor Customer Service gagal disimpan." }
                        saving = false
                    }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) { Text(if (saving) "Menyimpan..." else "Simpan Nomor CS") }
        } else {
            Text("Pengaturan nomor CS hanya tersedia untuk Super Admin.", color = Muted, fontSize = 12.sp)
        }
    }
}
