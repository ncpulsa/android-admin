package id.ncpulsa.admin.features.commissions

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
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.commissions.*
import id.ncpulsa.admin.ui.components.maskAdminPhone
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun CommissionsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminCommissionsRepository(context) }
    val scope = rememberCoroutineScope()
    var data by remember { mutableStateOf<AdminCommissionsData?>(null) }
    var tab by remember { mutableStateOf("Riwayat") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var editSettings by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var userAmount by remember { mutableStateOf("0") }
    var agentAmount by remember { mutableStateOf("0") }
    var resellerAmount by remember { mutableStateOf("0") }
    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repository.load() }.onSuccess { data = it }
                .onFailure { error = it.message ?: "Data komisi gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repository) { load() }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Manajemen Komisi", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Ringkasan, riwayat, penukaran, jaringan, dan pengaturan nominal", color = Muted, fontSize = 10.sp)
            }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp)
            else TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = ::load) { Text("Muat ulang", color = TealDark, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        }
        data?.let { d ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Metric("Jumlah", d.summary.commissionCount.toString(), Modifier.weight(1f))
                Metric("Disetujui", money(d.summary.approvedAmount), Modifier.weight(1f))
                Metric("Menunggu", money(d.summary.pendingAmount), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Metric("Referral", d.summary.resellerCount.toString(), Modifier.weight(1f))
                Metric("Min. beli", money(d.minimumPurchase), Modifier.weight(1f))
                Metric("Min. tukar", money(d.minimumExchange), Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("Riwayat", "Penukaran", "Jaringan", "Nominal").forEach { label ->
                FilterChip(selected = tab == label, onClick = { tab = label }, label = { Text(label, fontSize = 10.sp) })
            }
        }
        if (error != null) Text("Gagal memuat: " + error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val d = data
            if (d != null) when (tab) {
                "Riwayat" -> {
                    if (d.items.isEmpty()) item { EmptyText("Belum ada riwayat komisi.") }
                    items(d.items, key = { "c-" + it.id }) { CommissionCard(it) }
                }
                "Penukaran" -> {
                    if (d.exchanges.isEmpty()) item { EmptyText("Belum ada riwayat penukaran tercatat.") }
                    items(d.exchanges, key = { "e-" + it.id }) { ExchangeCard(it) }
                }
                "Jaringan" -> {
                    if (d.resellers.isEmpty()) item { EmptyText("Belum ada data jaringan referral.") }
                    items(d.resellers, key = { "r-" + it.id }) { ResellerCard(it) }
                }
                else -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Nominal komisi tetap per level", color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Metric("User", money(d.settings.user), Modifier.fillMaxWidth())
                        Metric("Agen", money(d.settings.agen), Modifier.fillMaxWidth())
                        Metric("Reseller", money(d.settings.reseller), Modifier.fillMaxWidth())
                        Button(onClick = { userAmount = d.settings.user.toString(); agentAmount = d.settings.agen.toString(); resellerAmount = d.settings.reseller.toString(); editSettings = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Atur Komisi", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                        Text("Perubahan berlaku untuk perhitungan komisi berikutnya sesuai aturan backend.", color = Muted, fontSize = 10.sp)
                    }
                }
            }
        }
    }
    if (editSettings) AlertDialog(
        onDismissRequest = { if (!saving) editSettings = false },
        title = { Text("Nominal Komisi per Level") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(userAmount, { userAmount = it.filter(Char::isDigit) }, label = { Text("User (Rupiah)") }, singleLine = true)
            OutlinedTextField(agentAmount, { agentAmount = it.filter(Char::isDigit) }, label = { Text("Agen (Rupiah)") }, singleLine = true)
            OutlinedTextField(resellerAmount, { resellerAmount = it.filter(Char::isDigit) }, label = { Text("Reseller (Rupiah)") }, singleLine = true)
            Text("Nilai harus bilangan bulat Rp0 sampai Rp1.000.000.000.", style = MaterialTheme.typography.bodySmall)
        } },
        confirmButton = {
            val u = userAmount.toLongOrNull(); val a = agentAmount.toLongOrNull(); val r = resellerAmount.toLongOrNull()
            Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving && u != null && a != null && r != null && u in 0..1_000_000_000L && a in 0..1_000_000_000L && r in 0..1_000_000_000L, onClick = {
                scope.launch {
                    saving = true; error = null
                    runCatching { repository.saveSettings(u!!, a!!, r!!) }.onSuccess { message = "Nominal komisi berhasil diperbarui."; editSettings = false; load() }
                        .onFailure { error = it.message ?: "Nominal komisi gagal disimpan." }
                    saving = false
                }
            }) { Text(if (saving) "Menyimpan..." else "Simpan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        },
        dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = { editSettings = false }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
    )
}
@Composable
private fun Metric(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(11.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, color = Muted, fontSize = 9.sp)
            Text(value, color = Ink, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}
@Composable
private fun CommissionCard(item: AdminCommissionItem) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.userName.ifBlank { item.username }, Modifier.weight(1f), color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Text(item.status.uppercase(), color = if (item.status == "approved") TealDark else Muted, fontSize = 9.sp)
            }
            Text("@${item.username} • ${item.userLevel}", color = Muted, fontSize = 10.sp)
            Text(money(item.amount), color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            if (item.productName.isNotBlank()) Text(item.productName, color = Muted, fontSize = 10.sp)
            if (item.destination.isNotBlank()) Text("Tujuan: ${item.destination}", color = Muted, fontSize = 10.sp)
            Text("Transaksi: ${item.transactionId}", color = Muted, fontSize = 9.sp)
            Text(dateWib(item.createdAt), color = Muted, fontSize = 9.sp)
        }
    }
}
@Composable
private fun ExchangeCard(item: AdminCommissionExchange) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.userName.ifBlank { item.username }, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text(money(item.amount), color = Ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("@${item.username} • ${maskAdminPhone(item.phone)}", color = Muted, fontSize = 10.sp)
            Text("Status: ${item.status} • ${dateWib(item.createdAt)}", color = Muted, fontSize = 10.sp)
        }
    }
}
@Composable
private fun ResellerCard(item: AdminCommissionReseller) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(item.name.ifBlank { item.username }, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Text("@${item.username} • ${item.level} • ${item.status}", color = Muted, fontSize = 10.sp)
            Text("Downline: ${item.downlineCount}", color = Ink, fontSize = 11.sp)
            Text("Total komisi disetujui: ${money(item.commissionTotal)}", color = TealDark, fontSize = 11.sp)
            if (item.phone.isNotBlank()) Text(maskAdminPhone(item.phone), color = Muted, fontSize = 10.sp)
        }
    }
}
@Composable
private fun EmptyText(value: String) { Text(value, color = Muted, modifier = Modifier.padding(vertical = 18.dp)) }
private fun money(value: Long) = "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(value)
private fun dateWib(value: String): String = runCatching {
    DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm 'WIB'", Locale("id", "ID"))
        .withZone(ZoneId.of("Asia/Jakarta")).format(Instant.parse(value))
}.getOrDefault(value)
