package id.ncpulsa.admin.features.finance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.finance.AdminFinanceRepository
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.data.finance.PromoBroadcast
import kotlinx.coroutines.launch

@Composable
internal fun PromotionsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminFinanceRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var rows by remember { mutableStateOf<List<PromoBroadcast>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var composeOpen by remember { mutableStateOf(false) }
    var confirmSend by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<PromoBroadcast?>(null) }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repo.promoHistory() }.onSuccess { rows = it }
                .onFailure { error = it.message ?: "Riwayat broadcast gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo, reloadSignal) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        
        Button(onClick = { title = ""; body = ""; imageUrl = ""; composeOpen = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Buat Broadcast", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        Text("Modul ini mengirim notifikasi push umum, bukan membuat kode voucher. Pengiriman dapat menjangkau banyak member.", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp)
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            item {
                FinanceInfoCard("Ringkasan", listOf(
                    "Total riwayat" to rows.size.toString(),
                    "Terkirim" to rows.count { it.status == "sent" }.toString(),
                    "Gagal" to rows.count { it.status == "failed" }.toString()
                ), "Status riwayat berasal dari hasil pengiriman Firebase.")
            }
            items(rows, key = { it.id }) { item ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Text(item.message, style = MaterialTheme.typography.bodyMedium)
                        Text("Status: " + item.status + " • " + item.channel, style = MaterialTheme.typography.bodySmall)
                        Text(item.createdAt, style = MaterialTheme.typography.labelSmall)
                        TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { deleteTarget = item }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Hapus Riwayat", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                    }
                }
            }
            if (rows.isEmpty() && !loading && error == null) item { Text("Belum ada riwayat broadcast.", fontSize = 11.sp) }
        }
    }

    if (composeOpen) AlertDialog(
        onDismissRequest = { if (!saving) composeOpen = false },
        title = { Text("Buat broadcast push") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { if (it.length <= 80) title = it }, label = { Text("Judul (maks. 80)") }, singleLine = true)
                OutlinedTextField(body, { if (it.length <= 500) body = it }, label = { Text("Pesan (maks. 500)") }, minLines = 3, maxLines = 5)
                OutlinedTextField(imageUrl, { if (it.length <= 2048) imageUrl = it }, label = { Text("URL gambar HTTPS (opsional)") }, singleLine = true)
                Text("Notifikasi akan dikirim ke perangkat member yang memiliki token push aktif.", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving && title.isNotBlank() && body.isNotBlank() && (imageUrl.isBlank() || imageUrl.startsWith("https://")),
                onClick = { confirmSend = true }) { Text("Lanjutkan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        },
        dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = { composeOpen = false }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
    )

    if (confirmSend) AlertDialog(
        onDismissRequest = { if (!saving) confirmSend = false },
        title = { Text("Kirim broadcast sekarang?") },
        text = { Text("Judul: " + title + "\n\nPesan: " + body + "\n\nTindakan ini akan mengirim notifikasi ke member dan tidak dapat ditarik kembali.") },
        confirmButton = {
            Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = {
                scope.launch {
                    saving = true
                    runCatching { repo.sendPromo(title, body, imageUrl) }.onSuccess { result ->
                        val total = result.optInt("total"); val sent = result.optInt("sent"); val failed = result.optInt("failed")
                        message = "Hasil broadcast: terkirim " + sent + " dari " + total + ", gagal " + failed + "."
                        confirmSend = false; composeOpen = false; load()
                    }.onFailure { error = it.message ?: "Broadcast gagal dikirim." }
                    saving = false
                }
            }) { Text(if (saving) "Mengirim..." else "Ya, Kirim", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        },
        dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = { confirmSend = false }) { Text("Kembali", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
    )

    deleteTarget?.let { item ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus riwayat broadcast?") },
            text = { Text("Riwayat \"" + item.title + "\" akan dihapus dari daftar. Notifikasi yang sudah terkirim tidak dapat ditarik dari perangkat member.") },
            confirmButton = {
                Button(modifier = Modifier.heightIn(min = 48.dp), onClick = {
                    scope.launch {
                        runCatching { repo.deletePromo(item.id) }.onSuccess {
                            message = "Riwayat broadcast dihapus."; deleteTarget = null; load()
                        }.onFailure { error = it.message ?: "Riwayat gagal dihapus." }
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("Hapus", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            },
            dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { deleteTarget = null }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
        )
    }
}
