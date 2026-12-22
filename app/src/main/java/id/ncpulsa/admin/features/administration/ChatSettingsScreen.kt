package id.ncpulsa.admin.features.administration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.administration.AdminOperationsStatusRepository
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.data.administration.ChatAiStatus
import kotlinx.coroutines.launch

@Composable
internal fun ChatSettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminOperationsStatusRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<ChatAiStatus?>(null) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var isSuperAdmin by remember { mutableStateOf(false) }
    var apiKey by remember { mutableStateOf("") }
    var enabled by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repository.chatAiStatus() }.onSuccess {
                status = it; enabled = it.enabled
            }.onFailure { error = it.message ?: "Status setelan Chat gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repository) {
        runCatching { repository.currentAdminRole() }.onSuccess { isSuperAdmin = it == "Super Admin" }
    }
    LaunchedEffect(repository, reloadSignal) { load() }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        status?.let { data ->
            AdministrationCard("Status AI", listOf(
                "API key" to if (data.configured) "Tersimpan terenkripsi" else "Belum dikonfigurasi",
                "Status AI" to if (data.enabled) "Aktif" else "Nonaktif",
                "Model utama" to data.model.ifBlank { "-" },
                "Model cadangan" to data.fallbackModel.ifBlank { "-" }
            ), "API key tidak pernah ditampilkan kembali. Mengosongkan kolom key tidak menghapus key tersimpan.")
        }
        if (isSuperAdmin) {
            OutlinedTextField(
                value = apiKey, onValueChange = { if (it.length <= 500) apiKey = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("API key Gemini baru (opsional)") },
                visualTransformation = PasswordVisualTransformation(), singleLine = true
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = enabled, onCheckedChange = { enabled = it }, enabled = !saving)
                Spacer(Modifier.width(8.dp))
                Text(if (enabled) "Asisten AI aktif" else "Asisten AI nonaktif")
            }
            Button(enabled = !saving && !testing && (apiKey.isBlank() || apiKey.length >= 20) && (!enabled || status?.configured == true || apiKey.length >= 20),
                onClick = {
                    scope.launch {
                        saving = true; error = null
                        runCatching { repository.updateChatAi(apiKey, enabled) }.onSuccess {
                            status = it; apiKey = ""; message = "Pengaturan AI berhasil disimpan."
                        }.onFailure { error = it.message ?: "Pengaturan AI gagal disimpan." }
                        saving = false
                    }
                }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (saving) "Menyimpan..." else "Simpan Pengaturan AI", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            OutlinedButton(enabled = !saving && !testing && (status?.configured == true),
                onClick = {
                    scope.launch {
                        testing = true; error = null
                        runCatching { repository.testChatAi() }.onSuccess { message = it }
                            .onFailure { error = it.message ?: "Tes koneksi AI gagal." }
                        testing = false
                    }
                }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (testing) "Menguji..." else "Tes Koneksi AI", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        } else {
            Text("Pengubahan dan tes koneksi hanya tersedia untuk Super Admin.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
        Text("Balasan manual admin tetap tersedia melalui menu Chat. Jangan bagikan API key melalui pesan atau tangkapan layar.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
