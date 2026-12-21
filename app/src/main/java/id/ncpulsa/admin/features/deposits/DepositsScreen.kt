package id.ncpulsa.admin.features.deposits

import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.deposits.AdminDepositData
import id.ncpulsa.admin.data.deposits.AdminDepositsPage
import id.ncpulsa.admin.data.deposits.AdminDepositsRepository
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun DepositsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminDepositsRepository(context) }
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<AdminDepositsPage?>(null) }
    var offset by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("pending") }
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var selectedDeposit by remember { mutableStateOf<AdminDepositData?>(null) }
    var selectedDecision by remember { mutableStateOf("") }
    var decisionNote by remember { mutableStateOf("") }
    var decisionLoading by remember { mutableStateOf(false) }
    var proofDeposit by remember { mutableStateOf<AdminDepositData?>(null) }
    var proofPreview by remember { mutableStateOf<id.ncpulsa.admin.data.deposits.DepositProofPreview?>(null) }
    var proofLoading by remember { mutableStateOf(false) }
    var proofError by remember { mutableStateOf<String?>(null) }

    val load: (Int, String) -> Unit = { targetOffset, targetStatus ->
        scope.launch {
            loading = true
            error = null
            runCatching { repository.loadPage(limit = 10, offset = targetOffset, status = targetStatus) }
                .onSuccess { page = it; offset = it.offset }
                .onFailure { error = it.message ?: "Deposit gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repository) { load(0, "pending") }
    val term = query.trim().lowercase(Locale("id", "ID"))
    val visible = page?.items.orEmpty().filter { item ->
        term.isBlank() || listOf(item.id, item.userId, item.username, item.amount.toString()).any {
            it.lowercase(Locale("id", "ID")).contains(term)
        }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Manajemen Deposit", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("Pantauan deposit • server otomatis menandai kedaluwarsa", fontSize = 11.sp, color = Muted)
            }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Teal)
            else TextButton(onClick = { load(offset, status) }) { Text("Muat ulang", color = TealDark) }
        }
        page?.summary?.let { summary ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F7F8)),
                border = BorderStroke(1.dp, Color(0xFFB9E3E6)),
                shape = RoundedCornerShape(13.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("Perlu diperiksa", color = TealDark, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text(summary.pending.toString() + " deposit menunggu keputusan", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Pastikan pembayaran sudah diterima sebelum menyetujui.", color = Muted, fontSize = 10.sp)
                    }
                    Button(onClick = { status = "pending"; query = ""; load(0, "pending") },
                        enabled = !loading, colors = ButtonDefaults.buttonColors(containerColor = TealDark),
                        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 10.dp)) { Text("Periksa ulang", fontSize = 11.sp) }
                }
            }
        }
        page?.summary?.let { s ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                SummaryTile("Disetujui", s.approved, Modifier.weight(1f))
                SummaryTile("Ditolak", s.rejected, Modifier.weight(1f))
                SummaryTile("Expired", s.expired, Modifier.weight(1f))
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("pending" to "Menunggu", "all" to "Semua", "approved" to "Disetujui",
                "rejected" to "Ditolak", "cancelled" to "Dibatalkan", "expired" to "Expired").forEach { pair ->
                FilterChip(selected = status == pair.first,
                    onClick = { if (status != pair.first) { status = pair.first; query = ""; load(0, pair.first) } },
                    label = { Text(pair.second, fontSize = 10.sp) })
            }
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, label = { Text("Cari deposit") },
            placeholder = { Text("Username, nominal, ID deposit, ID anggota") },
            shape = RoundedCornerShape(12.dp)
        )
        if (error != null) Text("Gagal memuat / memproses deposit: " + error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        successMessage?.let { message ->
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF7EF)),
                border = BorderStroke(1.dp, Color(0xFFB8DEC5)), shape = RoundedCornerShape(10.dp)) {
                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(message, modifier = Modifier.weight(1f), color = Color(0xFF21643A), fontSize = 11.sp)
                    TextButton(onClick = { successMessage = null }) { Text("Tutup", color = Color(0xFF21643A)) }
                }
            }
        }
        page?.let { Text("Menampilkan " + it.items.size + " dari " + it.summary.total + " deposit", color = Muted, fontSize = 11.sp) }
        LazyColumn(
            modifier = Modifier.weight(1f), contentPadding = PaddingValues(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            if (page != null && visible.isEmpty()) item {
                Text(if (page!!.items.isEmpty()) "Belum ada deposit pada filter ini." else "Tidak ada hasil pada halaman ini.",
                    color = Muted, modifier = Modifier.padding(vertical = 18.dp))
            }
            items(visible, key = { it.id }) { item ->
                DepositCard(item,
                    onDecision = { decision -> selectedDeposit = item; selectedDecision = decision; decisionNote = "" },
                    onViewProof = {
                        proofDeposit = item
                        proofPreview = null
                        proofError = null
                        proofLoading = true
                        scope.launch {
                            runCatching { repository.loadProof(item.id) }
                                .onSuccess { proofPreview = it }
                                .onFailure { proofError = it.message ?: "Bukti tidak dapat dibuka." }
                            proofLoading = false
                        }
                    }
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { load((offset - (page?.limit ?: 50)).coerceAtLeast(0), status) },
                enabled = !loading && offset > 0) { Text("Sebelumnya") }
            Text("Halaman " + (offset / (page?.limit ?: 50) + 1), fontSize = 10.sp, color = Muted)
            Button(onClick = { load(offset + (page?.limit ?: 50), status) },
                enabled = !loading && page != null && page!!.items.size == (page?.limit ?: 50)) { Text("Berikutnya") }
        }
        if (proofDeposit != null) {
            AlertDialog(
                onDismissRequest = { if (!proofLoading) proofDeposit = null },
                title = { Text("Bukti transfer • " + proofDeposit!!.username) },
                text = {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        if (proofLoading) CircularProgressIndicator(color = Teal)
                        else if (proofError != null) Text(proofError!!, color = MaterialTheme.colorScheme.error)
                        else proofPreview?.let { preview ->
                            Text(if (preview.mimeType == "application/pdf") "Pratinjau halaman pertama PDF" else "Pratinjau bukti transfer",
                                color = Muted, fontSize = 10.sp)
                            Image(bitmap = preview.bitmap.asImageBitmap(), contentDescription = "Bukti transfer deposit",
                                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp), contentScale = ContentScale.Fit)
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { proofDeposit = null }) { Text("Tutup") } }
            )
        }
        if (selectedDeposit != null) {
            val deposit = selectedDeposit!!
            val approving = selectedDecision == "approved"
            AlertDialog(
                onDismissRequest = { if (!decisionLoading) selectedDeposit = null },
                title = { Text(if (approving) "Setujui deposit?" else "Tolak deposit?") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(deposit.username + " • " + formatRupiah(deposit.amount))
                        Text("ID deposit: " + deposit.id, color = Muted, fontSize = 11.sp)
                        Text(if (approving) "Saldo anggota akan bertambah setelah server berhasil memproses persetujuan." else "Deposit akan ditolak dan saldo anggota tidak ditambahkan.", color = Muted, fontSize = 11.sp)
                        OutlinedTextField(value = decisionNote, onValueChange = { if (it.length <= 500) decisionNote = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Catatan admin (opsional)") }, minLines = 2, maxLines = 3)
                    }
                },
                confirmButton = {
                    Button(enabled = !decisionLoading, onClick = {
                        scope.launch {
                            decisionLoading = true
                            runCatching { repository.decide(deposit.id, selectedDecision, decisionNote) }
                                .onSuccess {
                                    successMessage = if (selectedDecision == "approved") "Deposit berhasil disetujui. Saldo anggota telah diproses server."
                                        else "Deposit berhasil ditolak."
                                    selectedDeposit = null
                                    load(offset, status)
                                }
                                .onFailure { error = it.message ?: "Keputusan deposit gagal disimpan." }
                            decisionLoading = false
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = if (approving) TealDark else MaterialTheme.colorScheme.error)) { Text(if (decisionLoading) "Memproses..." else if (approving) "Ya, Setujui" else "Ya, Tolak") }
                },
                dismissButton = { TextButton(enabled = !decisionLoading, onClick = { selectedDeposit = null }) { Text("Batal") } }
            )
        }
    }
}

@Composable
private fun SummaryTile(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(11.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(horizontal = 9.dp, vertical = 8.dp)) {
            Text(label, fontSize = 9.sp, color = Muted, maxLines = 1)
            Text(value.toString(), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
    }
}

@Composable
private fun DepositCard(item: AdminDepositData, onDecision: (String) -> Unit, onViewProof: () -> Unit) {
    val statusColor = when (item.status.lowercase()) {
        "approved" -> TealDark
        "rejected" -> MaterialTheme.colorScheme.error
        "expired", "cancelled" -> Muted
        else -> Color(0xFF9A6A16)
    }
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.username.ifBlank { "Anggota NcPulsa" }, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("ID anggota: " + item.userId, color = Muted, fontSize = 9.sp)
                }
                Surface(color = statusColor.copy(alpha = 0.10f), shape = RoundedCornerShape(50)) {
                    Text(item.status.replace("_", " ").uppercase(), modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        color = statusColor, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                }
            }
            Text("Nominal: " + formatRupiah(item.amount), color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text("Nomor deposit: " + item.id, color = Muted, fontSize = 9.sp)
            Text("Dibuat " + formatWib(item.createdAt), color = Muted, fontSize = 10.sp)
            if (item.expiresAt.isNotBlank()) Text("Kedaluwarsa: " + formatWib(item.expiresAt), color = Muted, fontSize = 10.sp)
            if (item.hasProof) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Bukti transfer tersedia", color = TealDark, fontSize = 10.sp)
                    TextButton(onClick = onViewProof, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                        Text("Lihat bukti", fontSize = 11.sp, color = TealDark)
                    }
                }
            } else Text("Belum ada bukti transfer", color = Muted, fontSize = 10.sp)
            if (item.adminNote.isNotBlank()) Text("Catatan: " + item.adminNote, color = Muted, fontSize = 10.sp)
            if (item.status.equals("pending", ignoreCase = true)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { onDecision("approved") }, modifier = Modifier.weight(1f).heightIn(min = 46.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealDark),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp)) { Text("✓  Setujui deposit", fontSize = 11.sp) }
                    OutlinedButton(onClick = { onDecision("rejected") }, modifier = Modifier.weight(1f).heightIn(min = 46.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 11.dp)) { Text("Tolak", fontSize = 11.sp) }
                }
            }
        }
    }
}

private fun formatRupiah(value: Long): String =
    "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(value)

private fun formatWib(value: String): String = runCatching {
    DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm 'WIB'", Locale("id", "ID"))
        .withZone(ZoneId.of("Asia/Jakarta")).format(Instant.parse(value))
}.getOrDefault(value)
