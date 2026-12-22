package id.ncpulsa.admin.features.reports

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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.reports.*
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun ReportsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminReportsRepository(context) }
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var exportLoading by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    var data by remember { mutableStateOf<AdminReportData?>(null) }
    var from by remember { mutableStateOf("1970-01-01") }
    var to by remember { mutableStateOf("9999-12-31") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    fun load() {
        if (!from.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) || !to.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) || from > to) {
            error = "Tanggal harus YYYY-MM-DD dan tanggal awal tidak boleh melewati tanggal akhir."; return
        }
        scope.launch {
            loading = true; error = null
            runCatching { repo.load(from, to) }.onSuccess { data = it }
                .onFailure { error = it.message ?: "Laporan gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) { load() }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Laporan", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Ringkasan transaksi, deposit, komisi, dan produk", color = Muted, fontSize = 10.sp)
            }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp)
            else TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = ::load) { Text("Muat ulang", color = TealDark, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(from, { from = it }, Modifier.weight(1f), label = { Text("Dari") }, singleLine = true, placeholder = { Text("YYYY-MM-DD") })
            OutlinedTextField(to, { to = it }, Modifier.weight(1f), label = { Text("Sampai") }, singleLine = true, placeholder = { Text("YYYY-MM-DD") })
        }
        Button(onClick = ::load, enabled = !loading, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Tampilkan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        OutlinedButton(onClick = {
            if (!from.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) || !to.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) || from > to) {
                error = "Tanggal ekspor tidak valid."
            } else scope.launch {
                exportLoading = true; error = null
                runCatching { repo.exportCsv(from, to) }.onSuccess {
                    clipboard.setText(AnnotatedString(it))
                    message = "CSV transaksi berhasil disalin. Tempelkan ke aplikasi spreadsheet."
                }.onFailure { error = it.message ?: "Ekspor CSV gagal." }
                exportLoading = false
            }
        }, enabled = !exportLoading, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text(if (exportLoading) "Menyiapkan CSV..." else "Salin Ekspor CSV Transaksi", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
            val d = data
            if (d != null) {
                item { Text("Periode: ${d.from} s.d. ${d.to}", color = Muted, fontSize = 11.sp) }
                item { SectionTitle("Transaksi") }
                items(d.transactions, key = { "t-" + it.status }) { ReportStatusCard(it, true) }
                item { SectionTitle("Deposit") }
                items(d.deposits, key = { "d-" + it.status }) { ReportStatusCard(it, false) }
                item { SectionTitle("Komisi") }
                items(d.commissions, key = { "c-" + it.status }) { ReportStatusCard(it, false) }
                item { SectionTitle("Pengguna per level") }
                items(d.users, key = { it.level }) { SimpleReportCard(it.level, it.count.toString() + " akun") }
                item { SectionTitle("Produk terlaris") }
                items(d.bestSellers, key = { it.name }) { SimpleReportCard(it.name, "${it.sold} terjual • ${rupiah(it.revenue)}") }
                if (d.transactions.isEmpty() && d.deposits.isEmpty() && d.commissions.isEmpty()) item { Text("Belum ada data pada periode ini.", color = Muted) }
            }
        }
    }
}
@Composable private fun SectionTitle(value: String) { Text(value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
@Composable private fun ReportStatusCard(row: ReportRow, transaction: Boolean) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(11.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text(row.status.ifBlank { "Tidak diketahui" }.uppercase(), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 11.sp); Text("${row.count} data", color = Muted, fontSize = 10.sp) }
            Column(horizontalAlignment = Alignment.End) { Text(rupiah(row.amount), color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp); if (transaction) Text("Laba: ${rupiah(row.profit)}", color = TealDark, fontSize = 10.sp) }
        }
    }
}
@Composable private fun SimpleReportCard(title: String, value: String) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(11.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium); Text(value, color = TealDark, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
private fun rupiah(value: Long) = "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(value)
