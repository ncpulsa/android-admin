package id.ncpulsa.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.audit.AdminAuditEntry
import id.ncpulsa.admin.data.audit.AdminAuditRepository
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun AdminLoginLogDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val repository = remember(context) { AdminAuditRepository(context) }
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf<List<AdminAuditEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun loadLoginLogs() {
        scope.launch {
            loading = true
            error = null
            runCatching { repository.load(200).filter { it.action.equals("admin.login", ignoreCase = true) } }
                .onSuccess { entries = it }
                .onFailure { error = it.message ?: "Riwayat login gagal dimuat." }
            loading = false
        }
    }

    LaunchedEffect(repository) { loadLoginLogs() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Riwayat Login Admin") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Hanya login admin yang berhasil dicatat. Aktivitas lain tidak ditampilkan di sini.",
                    color = Muted,
                    fontSize = 11.sp
                )
                if (loading) Text("Memuat riwayat login...", color = Muted, fontSize = 12.sp)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
                if (!loading && entries.isEmpty() && error == null) {
                    Text("Belum ada riwayat login admin.", color = Muted, fontSize = 12.sp)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5FAFB))
                        ) {
                            Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    "Username: ${entry.admin.ifBlank { "Tidak tersedia" }}",
                                    color = Ink,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text("Login berhasil", color = Teal, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                Text(formatAdminLoginTime(entry.createdAt), color = Muted, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
        dismissButton = {
            TextButton(enabled = !loading, onClick = { loadLoginLogs() }) { Text("Muat ulang") }
        }
    )
}

private fun formatAdminLoginTime(value: String): String = runCatching {
    DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm 'WIB'", Locale("id", "ID"))
        .withZone(ZoneId.of("Asia/Jakarta"))
        .format(Instant.parse(value))
}.getOrDefault(value)
