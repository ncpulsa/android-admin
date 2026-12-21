package id.ncpulsa.admin.features.administration

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.administration.AdminOperationsStatusRepository
import id.ncpulsa.admin.data.administration.IdentitySecurityStatus
import kotlinx.coroutines.launch

@Composable
internal fun IdentitySecurityScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminOperationsStatusRepository(context) }
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<IdentitySecurityStatus?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true
            error = null
            runCatching { repository.identitySecurityStatus() }
                .onSuccess { status = it }
                .onFailure { error = it.message ?: "Status keamanan identitas gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repository) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AdministrationHeader("Keamanan Identitas", "Status kunci perlindungan NIK • hanya baca", loading, ::load)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        status?.let { data ->
            val sourceLabel = when (data.source) {
                "environment" -> "Cloudflare Worker environment"
                "panel" -> "Tersimpan terenkripsi di database"
                "missing" -> "Belum dikonfigurasi"
                else -> data.source.ifBlank { "Tidak diketahui" }
            }
            AdministrationCard("Kunci HMAC identitas", listOf(
                "Status" to if (data.configured) "Terkonfigurasi" else "Belum dikonfigurasi",
                "Sumber" to sourceLabel,
                "Dapat dipasang" to if (data.canSet) "Ya, sesuai syarat server" else "Tidak"
            ), "Nilai kunci tidak pernah dibaca atau ditampilkan oleh APK. Dokumen KTP dan selfie tetap berada di Google Drive.")
            Text("Pemasangan atau penggantian kunci dapat memengaruhi kemampuan membaca data identitas yang sudah tersimpan. Karena itu, APK hanya menampilkan status dan tidak menyediakan tombol perubahan.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        } ?: if (!loading && error == null) {
            Text("Status belum tersedia.", fontSize = 11.sp)
        } else {
            Unit
        }
    }
}