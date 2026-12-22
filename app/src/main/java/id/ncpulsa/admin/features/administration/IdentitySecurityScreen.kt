package id.ncpulsa.admin.features.administration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.administration.AdminOperationsStatusRepository
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.data.administration.IdentitySecurityStatus
import kotlinx.coroutines.launch

@Composable
internal fun IdentitySecurityScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminOperationsStatusRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf<IdentitySecurityStatus?>(null) }
    var isSuperAdmin by remember { mutableStateOf(false) }
    var secret by remember { mutableStateOf("") }
    var confirmSecret by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var confirmInstall by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repository.identitySecurityStatus() }.onSuccess { status = it }
                .onFailure { error = it.message ?: "Status keamanan identitas gagal dimuat." }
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
            ), "Nilai kunci tidak pernah dibaca atau ditampilkan. Dokumen KTP dan selfie tetap berada di Google Drive.")
            if (data.canSet && isSuperAdmin) {
                Text("Pemasangan hanya dapat dilakukan satu kali sebelum ada data verifikasi identitas. Kunci yang dipasang tidak dapat diganti melalui panel.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                OutlinedTextField(secret, { if (it.length <= 512) secret = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Secret HMAC baru (32–512 karakter)") },
                    visualTransformation = PasswordVisualTransformation(), singleLine = true)
                OutlinedTextField(confirmSecret, { if (it.length <= 512) confirmSecret = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Ulangi secret HMAC") },
                    visualTransformation = PasswordVisualTransformation(), singleLine = true)
                Button(modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = !saving && secret.length in 32..512 && secret == confirmSecret,
                    onClick = { confirmInstall = true }) { Text("Pasang Kunci Sekali Saja", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            } else if (!isSuperAdmin) {
                Text("Pengelolaan kunci hanya tersedia untuk Super Admin.", fontSize = 11.sp)
            }
        } ?: if (!loading && error == null) {
            Text("Status belum tersedia.", fontSize = 11.sp)
        } else Unit
    }

    if (confirmInstall) AlertDialog(
        onDismissRequest = { if (!saving) confirmInstall = false },
        title = { Text("Konfirmasi pemasangan kunci") },
        text = { Text("Pemasangan ini bersifat satu kali. Backend hanya mengizinkan jika belum ada kunci dan belum ada data verifikasi identitas. Kunci tidak dapat diganti melalui panel setelah tersimpan. Lanjutkan hanya jika secret telah disimpan dengan aman di tempat pengelolaan rahasia.") },
        confirmButton = {
            Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = {
                scope.launch {
                    saving = true; error = null
                    runCatching { repository.setIdentitySecuritySecret(secret) }.onSuccess {
                        message = it; secret = ""; confirmSecret = ""; confirmInstall = false; load()
                    }.onFailure { error = it.message ?: "Kunci gagal dipasang." }
                    saving = false
                }
            }) { Text(if (saving) "Memasang..." else "Konfirmasi Pasang", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        },
        dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = { confirmInstall = false }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
    )
}
