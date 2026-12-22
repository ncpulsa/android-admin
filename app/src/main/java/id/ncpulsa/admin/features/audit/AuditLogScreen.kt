package id.ncpulsa.admin.features.audit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.data.audit.AdminAuditEntry
import id.ncpulsa.admin.data.audit.AdminAuditRepository
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun AuditLogScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminAuditRepository(context) }
    val scope = rememberCoroutineScope()
    var entries by remember { mutableStateOf<List<AdminAuditEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repo.load() }.onSuccess { entries = it }
                .onFailure { error = it.message ?: "Audit log gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) { load() }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Audit Log", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold); Text("Aktivitas admin terbaru • maksimal 100 catatan", color = Muted, fontSize = 10.sp) }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp)
            else TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = ::load) { Text("Muat ulang", color = Teal, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        }
        Text("Informasi IP dan detail mentah tidak ditampilkan untuk mengurangi paparan data sensitif.", color = Muted, fontSize = 10.sp)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 10.dp)) {
            if (!loading && entries.isEmpty() && error == null) item { Text("Belum ada aktivitas audit.", color = Muted) }
            items(entries, key = { it.id }) { AuditCard(it) }
        }
    }
}
@Composable private fun AuditCard(entry: AdminAuditEntry) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(11.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(entry.action.ifBlank { "Aktivitas" }, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text("Admin: ${entry.admin.ifBlank { "Tidak diketahui" }}", color = Muted, fontSize = 10.sp)
            Text("Entitas: ${entry.entity} • ID: ${entry.entityId}", color = Muted, fontSize = 10.sp)
            Text(formatAuditTime(entry.createdAt), color = Muted, fontSize = 10.sp)
        }
    }
}
private fun formatAuditTime(value: String): String = runCatching {
    DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm 'WIB'", Locale("id", "ID"))
        .withZone(ZoneId.of("Asia/Jakarta")).format(Instant.parse(value))
}.getOrDefault(value)
