package id.ncpulsa.admin.features.administration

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
import id.ncpulsa.admin.data.administration.AdminOperationsStatusRepository
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.data.administration.DemoAccountStatus
import kotlinx.coroutines.launch

@Composable
internal fun DemoAccountScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminOperationsStatusRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<DemoAccountStatus?>(null) }
    var isSuperAdmin by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repository.demoAccountStatus() }.onSuccess { status = it }
                .onFailure { error = it.message ?: "Status akun demo gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repository, reloadSignal) {
        runCatching { repository.currentAdminRole() }.onSuccess { isSuperAdmin = it == "Super Admin" }
        load()
    }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        status?.let { data ->
            if (!data.exists) {
                AdministrationCard("Akun demo", listOf("Status" to "Belum tersedia"), "Buat akun demo resmi dari bagian tindakan di bawah.")
            } else {
                AdministrationCard("Akun demo terdaftar", listOf(
                    "Nama" to data.name.ifBlank { "Demo NcPulsa" },
                    "Username" to data.username,
                    "Email" to maskEmail(data.email),
                    "Nomor telepon" to maskPhone(data.phone),
                    "Status akun" to data.status,
                    "Saldo wallet" to "Rp " + data.walletBalance,
                    "Transaksi" to data.transactionCount.toString(),
                    "Aktivitas keuangan" to data.financialActivityCount.toString()
                ), "Backend menolak reset password bila akun demo sudah memiliki saldo atau riwayat transaksi.")
            }
        }
        if (isSuperAdmin) {
            Text("Buat akun demo jika belum ada, atau perbarui kata sandi jika akun masih memenuhi syarat backend.", style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(password, { if (it.length <= 128) password = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("Kata sandi baru (8–128 karakter)") },
                visualTransformation = PasswordVisualTransformation(), singleLine = true)
            OutlinedTextField(confirmPassword, { if (it.length <= 128) confirmPassword = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("Ulangi kata sandi") },
                visualTransformation = PasswordVisualTransformation(), singleLine = true)
            Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving && password.length in 8..128 && password == confirmPassword,
                onClick = {
                    scope.launch {
                        saving = true; error = null
                        runCatching { repository.createOrResetDemoAccount(password) }.onSuccess {
                            message = it; password = ""; confirmPassword = ""; load()
                        }.onFailure { error = it.message ?: "Akun demo gagal disimpan." }
                        saving = false
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text(if (saving) "Menyimpan..." else "Buat / Perbarui Akun Demo".heightIn(min = 48.dp), maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        } else {
            Text("Pengelolaan akun demo hanya tersedia untuk Super Admin.", fontSize = 11.sp)
        }
        Text("Akun demo hanya untuk melihat fitur dan tidak dapat bertransaksi. Tindakan tidak mengubah akun member lain.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun maskEmail(value: String): String {
    val parts = value.split("@", limit = 2)
    if (parts.size != 2) return if (value.isBlank()) "-" else "••••"
    return parts[0].take(1) + "•••@" + parts[1]
}

private fun maskPhone(value: String): String =
    if (value.length <= 4) "••••" else "••••••" + value.takeLast(4)
