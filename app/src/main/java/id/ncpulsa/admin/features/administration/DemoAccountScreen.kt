package id.ncpulsa.admin.features.administration

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.administration.AdminOperationsStatusRepository
import id.ncpulsa.admin.data.administration.DemoAccountStatus
import kotlinx.coroutines.launch

@Composable
internal fun DemoAccountScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminOperationsStatusRepository(context) }
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<DemoAccountStatus?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true
            error = null
            runCatching { repository.demoAccountStatus() }
                .onSuccess { status = it }
                .onFailure { error = it.message ?: "Status akun demo gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repository) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        AdministrationHeader("Akun Demo Play Store", "Pemeriksaan akun demo • hanya baca", loading, ::load)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        status?.let { data ->
            if (!data.exists) {
                AdministrationCard("Akun demo", listOf("Status" to "Belum tersedia"), "Server belum menemukan akun demo. APK tidak membuat atau mengubah akun secara otomatis.")
            } else {
                AdministrationCard("Akun demo terdaftar", listOf(
                    "Nama" to data.name.ifBlank { "Demo NcPulsa" },
                    "Username" to data.username,
                    "Email" to maskEmail(data.email),
                    "Nomor telepon" to maskPhone(data.phone),
                    "Status akun" to data.status,
                    "Transaksi" to data.transactionCount.toString(),
                    "Aktivitas keuangan" to data.financialActivityCount.toString()
                ), "Informasi kontak disamarkan. Pengaturan kata sandi atau pembuatan akun demo belum diaktifkan di APK.")
            }
        } ?: if (!loading && error == null) {
            Text("Status belum tersedia.", fontSize = 11.sp)
        } else {
            Unit
        }
        Text("Pemeriksaan ini tidak mengubah akun member, saldo, riwayat transaksi, atau kata sandi.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun maskEmail(value: String): String {
    val parts = value.split("@", limit = 2)
    if (parts.size != 2) return if (value.isBlank()) "-" else "••••"
    val name = parts[0]
    return (name.take(1) + "•••@" + parts[1])
}

private fun maskPhone(value: String): String =
    if (value.length <= 4) "••••" else "••••••" + value.takeLast(4)