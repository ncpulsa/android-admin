package id.ncpulsa.admin.features.administration

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.administration.AdminOperationsStatusRepository
import id.ncpulsa.admin.data.administration.ChatAiStatus
import kotlinx.coroutines.launch

@Composable
internal fun ChatSettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminOperationsStatusRepository(context) }
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<ChatAiStatus?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true
            error = null
            runCatching { repository.chatAiStatus() }
                .onSuccess { status = it }
                .onFailure { error = it.message ?: "Status setelan Chat gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repository) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AdministrationHeader("Setelan Chat", "Status asisten AI dan konfigurasi layanan • hanya baca", loading, ::load)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        status?.let { data ->
            AdministrationCard("Asisten AI untuk Live Chat", listOf(
                "API key" to if (data.configured) "Tersimpan terenkripsi" else "Belum dikonfigurasi",
                "Status AI" to if (data.enabled) "Aktif" else "Nonaktif",
                "Model utama" to data.model.ifBlank { "-" },
                "Model cadangan" to data.fallbackModel.ifBlank { "-" }
            ), "Nilai API key tidak pernah ditampilkan. Pengubahan konfigurasi dan tes koneksi belum diaktifkan di APK.")
            Text("Balasan manual admin tetap tersedia melalui menu Chat. Status ini hanya menunjukkan konfigurasi AI di server.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } ?: if (!loading && error == null) {
            Text("Status belum tersedia.", fontSize = 11.sp)
        } else {
            Unit
        }
    }
}