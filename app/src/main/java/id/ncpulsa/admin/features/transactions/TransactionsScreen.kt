package id.ncpulsa.admin.features.transactions

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.transactions.AdminTransactionData
import id.ncpulsa.admin.data.transactions.AdminTransactionsPage
import id.ncpulsa.admin.data.transactions.AdminTransactionsRepository
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun TransactionsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminTransactionsRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<AdminTransactionsPage?>(null) }
    var offset by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("") }
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val load: (Int, String) -> Unit = { targetOffset, targetStatus ->
        scope.launch {
            loading = true
            error = null
            runCatching { repository.loadPage(limit = 10, offset = targetOffset, status = targetStatus) }
                .onSuccess { page = it; offset = it.offset }
                .onFailure { error = it.message ?: "Transaksi gagal dimuat." }
            loading = false
        }
    }

    LaunchedEffect(repository, reloadSignal) { load(offset, status) }
    val term = query.trim().lowercase(Locale("id", "ID"))
    val visibleItems = page?.items.orEmpty().filter { item ->
        term.isBlank() || listOf(item.id, item.username, item.productName, item.destination)
            .any { it.lowercase(Locale("id", "ID")).contains(term) }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("" to "Semua", "pending" to "Menunggu", "success" to "Sukses", "failed" to "Gagal").forEach { (value, label) ->
                FilterChip(
                    selected = status == value,
                    onClick = { if (status != value) { status = value; query = ""; load(0, value) } },
                    label = { Text(label, fontSize = 10.sp) }
                )
            }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Cari pada halaman ini") },
            placeholder = { Text("ID, username, produk, atau tujuan") },
            shape = RoundedCornerShape(12.dp)
        )

        if (error != null) Text("Gagal memuat transaksi: $error", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        page?.let { Text("Total sesuai filter: ${it.total} • Menampilkan ${it.items.size}", color = Muted, fontSize = 11.sp) }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            if (page != null && visibleItems.isEmpty()) {
                item { Text(if (page!!.items.isEmpty()) "Belum ada transaksi." else "Tidak ada hasil pada halaman ini.", color = Muted, modifier = Modifier.padding(vertical = 18.dp)) }
            }
            items(visibleItems, key = { it.id }) { TransactionCard(it) }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { load((offset - (page?.limit ?: 10)).coerceAtLeast(0), status) }, modifier = Modifier.heightIn(min = 48.dp), enabled = !loading && offset > 0) { Text("<", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            Text("Halaman ${offset / (page?.limit ?: 10) + 1}", fontSize = 10.sp, color = Muted)
            Button(modifier = Modifier.heightIn(min = 48.dp), 
                onClick = { load(offset + (page?.limit ?: 10), status) },
                enabled = !loading && page != null && offset + page!!.items.size < page!!.total
            ) { Text(">", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
private fun TransactionCard(item: AdminTransactionData) {
    val context = LocalContext.current
    val statusColor = when (item.status.lowercase()) {
        "success" -> TealDark
        "failed" -> MaterialTheme.colorScheme.error
        else -> Muted
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
        border = BorderStroke(1.dp, Line)
    ) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.productName.ifBlank { "Transaksi NcPulsa" }, modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(item.status.uppercase(), color = statusColor, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            }
            Text("@${item.username} • ${item.destination}", color = Muted, fontSize = 11.sp)
            Text("ID transaksi: ${item.id}", color = Muted, fontSize = 9.sp)
            if (item.providerRef.isNotBlank()) Text("Referensi provider: ${item.providerRef}", color = Muted, fontSize = 9.sp)
            Text("Harga modal: ${formatRupiah(item.costPrice)}", color = Muted, fontSize = 10.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Harga jual: " + formatRupiah(item.sellingPrice), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Text("Profit ${formatRupiah(item.profit)}", color = TealDark, fontSize = 10.sp)
            }
            if (item.serialNumber.isNotBlank()) Text("SN: ${item.serialNumber}", color = Ink, fontSize = 10.sp)
            if (item.providerMessage.isNotBlank()) Text("Keterangan provider: " + item.providerMessage, color = Muted, fontSize = 10.sp, maxLines = 3)
            if (item.createdAt.isNotBlank()) Text("Dibuat: " + formatWib(item.createdAt), color = Muted, fontSize = 9.sp)
            if (item.updatedAt.isNotBlank() && item.updatedAt != item.createdAt) Text("Diperbarui: " + formatWib(item.updatedAt), color = Muted, fontSize = 9.sp)
            OutlinedButton(
                onClick = {
                    val statusLabel = when (item.status.lowercase()) {
                        "success" -> "Sukses"
                        "failed" -> "Gagal"
                        "pending" -> "Menunggu"
                        else -> item.status.ifBlank { "Tidak diketahui" }
                    }
                    val complaint = """
                        KOMPLAIN TRANSAKSI NCPULSA
                        ID Transaksi: \${item.id.ifBlank { "Belum tersedia" }}
                        Nomor Tujuan: \${item.destination.ifBlank { "Belum tersedia" }}
                        Tanggal/Jam: \${item.createdAt.takeIf { it.isNotBlank() }?.let(::formatWib) ?: "Belum tersedia"}
                        Serial Number (SN): \${item.serialNumber.ifBlank { "Belum tersedia" }}
                        Status: $statusLabel
                    """.trimIndent()
                    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Detail Komplain Transaksi NcPulsa", complaint))
                    Toast.makeText(context, "Detail transaksi berhasil disalin", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
            ) {
                Text("Salin Detail untuk Komplain", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun formatRupiah(value: Long): String =
    "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(value)

private fun formatWib(value: String): String = runCatching {
    DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm 'WIB'", Locale("id", "ID"))
        .withZone(ZoneId.of("Asia/Jakarta"))
        .format(Instant.parse(value))
}.getOrDefault(value)
