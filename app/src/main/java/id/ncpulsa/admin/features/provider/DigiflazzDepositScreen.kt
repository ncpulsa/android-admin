package id.ncpulsa.admin.features.provider

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.provider.AdminProviderRepository
import id.ncpulsa.admin.data.provider.DigiflazzProviderSnapshot
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
internal fun DigiflazzDepositScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminProviderRepository(context) }
    val scope = rememberCoroutineScope()
    val reloadSignal = LocalAdminReloadSignal.current
    var snapshot by remember { mutableStateOf<DigiflazzProviderSnapshot?>(null) }
    var privileged by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var working by remember { mutableStateOf(false) }
    var type by remember { mutableStateOf("individual") }
    var bank by remember { mutableStateOf("Flip") }
    var amount by remember { mutableStateOf("200000") }
    var owner by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<JSONObject?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var statusAction by remember { mutableStateOf<Pair<String, String>?>(null) }
    var selectedDepositDetail by remember { mutableStateOf<id.ncpulsa.admin.data.provider.ProviderLog?>(null) }
    fun load() { scope.launch {
        loading = true
        runCatching { repo.digiflazzSnapshot() }.onSuccess { snapshot = it }
            .onFailure { error = it.message ?: "Status deposit gagal dimuat." }
        loading = false
    } }
    LaunchedEffect(repo, reloadSignal) {
        runCatching { repo.currentAdminRole() }.onSuccess { privileged = it == "Super Admin" || it == "Developer" }
            .onFailure { error = it.message ?: "Hak akses admin gagal diperiksa." }
        load()
    }
    val methods = if (type == "individual") listOf("Flip", "ShopeePay") else listOf("BCA", "MANDIRI", "BRI", "BNI")
    Column(modifier.fillMaxSize().padding(16.dp)) {
        selectedDepositDetail?.let { detail ->
            AlertDialog(
                onDismissRequest = { selectedDepositDetail = null },
                title = { Text("Detail tiket ${detail.reference}") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DepositInfo("Metode pembayaran", detail.depositPaymentMethod.ifBlank { "-" })
                        DepositInfo("Bank tujuan", detail.depositBank.ifBlank { "-" })
                        Text("Nomor rekening / VA", color = Muted, fontSize = 10.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(detail.depositAccountNo.ifBlank { "Data rekening tidak tersedia" }, Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
                            OutlinedButton(enabled = detail.depositAccountNo.isNotBlank(), onClick = {
                                copyDepositValue(context, "Nomor rekening", detail.depositAccountNo)
                            }) { Text("Salin") }
                        }
                        Text("Nominal transfer", color = Muted, fontSize = 10.sp)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val amountLabel = detail.depositAmount.toLongOrNull()?.let {
                                "Rp " + String.format(java.util.Locale("id", "ID"), "%,d", it).replace(',', '.')
                            } ?: detail.depositAmount.ifBlank { "Data nominal tidak tersedia" }
                            Text(amountLabel, Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
                            OutlinedButton(enabled = detail.depositAmount.isNotBlank(), onClick = {
                                copyDepositValue(context, "Nominal transfer", detail.depositAmount)
                            }) { Text("Salin") }
                        }
                        DepositInfo("Catatan transfer", detail.depositNotes.ifBlank { "-" })
                        Text("Detail ini tetap dapat dibuka dari riwayat kapan saja.", color = Muted, fontSize = 10.sp)
                    }
                },
                confirmButton = { TextButton(onClick = { selectedDepositDetail = null }) { Text("Tutup") } }
            )
        }
        statusAction?.let { (refId, newStatus) ->
            AlertDialog(
                onDismissRequest = { statusAction = null },
                title = { Text(if (newStatus == "success") "Konfirmasi deposit berhasil" else "Konfirmasi deposit gagal") },
                text = {
                    Text(
                        if (newStatus == "success")
                            "Tandai $refId berhasil hanya jika pembayaran benar-benar diterima dan saldo Buyer Digiflazz sudah bertambah. Pembuatan tiket saja bukan bukti pembayaran."
                        else
                            "Tandai $refId gagal hanya setelah dipastikan pembayaran tidak berhasil. Status akhir tidak dapat diubah kembali."
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        statusAction = null
                        scope.launch {
                            working = true
                            error = null
                            runCatching { repo.setDigiflazzDepositStatus(refId, newStatus) }
                                .onSuccess {
                                    message = "Status $refId diperbarui menjadi $newStatus."
                                    load()
                                }
                                .onFailure { error = it.message ?: "Status deposit gagal diperbarui." }
                            working = false
                        }
                    }) { Text("Konfirmasi") }
                },
                dismissButton = {
                    TextButton(onClick = { statusAction = null }) { Text("Batal") }
                }
            )
        }
        Text(
            "Khusus pengisian saldo Buyer Digiflazz, terpisah dari deposit member.",
            color = Muted,
            fontSize = 11.sp
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 11.sp) }
        message?.let { Text(it, color = TealDark, fontSize = 11.sp) }
        snapshot?.let { data ->
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Status Production", color = Ink, fontWeight = FontWeight.Bold)
                            Text(if (data.productionEnabled) "AKTIF" else "NONAKTIF", color = if (data.productionEnabled) TealDark else MaterialTheme.colorScheme.error)
                            Text("Production Key: " + if (data.credentialsConfigured) "tersimpan" else "belum tersimpan", color = Muted, fontSize = 10.sp)
                            Text("Sakelar Production dikelola dari menu Provider dan tidak diaktifkan otomatis di halaman ini.", color = Muted, fontSize = 10.sp)
                        }
                    }
                }
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Buat tiket deposit", color = Ink, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = type == "individual", onClick = { type = "individual"; bank = "Flip"; result = null }, label = { Text("Perorangan") })
                                FilterChip(selected = type == "company", onClick = { type = "company"; bank = "BCA"; result = null }, label = { Text("Perusahaan") })
                            }
                            Text("Metode pembayaran", color = Muted, fontSize = 10.sp)
                            var methodMenuExpanded by remember { mutableStateOf(false) }
                            Box(Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = bank,
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Pilih metode pembayaran") },
                                    trailingIcon = {
                                        IconButton(onClick = { methodMenuExpanded = !methodMenuExpanded }) {
                                            Icon(
                                                if (methodMenuExpanded) androidx.compose.material.icons.Icons.Default.ExpandLess
                                                else androidx.compose.material.icons.Icons.Default.ExpandMore,
                                                contentDescription = "Pilih metode pembayaran"
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                DropdownMenu(
                                    expanded = methodMenuExpanded,
                                    onDismissRequest = { methodMenuExpanded = false },
                                    modifier = Modifier.fillMaxWidth(0.88f)
                                ) {
                                    methods.forEach { method ->
                                        DropdownMenuItem(
                                            text = { Text(method, fontWeight = if (bank == method) FontWeight.Bold else FontWeight.Normal) },
                                            onClick = {
                                                bank = method
                                                result = null
                                                methodMenuExpanded = false
                                            },
                                            trailingIcon = if (bank == method) {
                                                { Icon(androidx.compose.material.icons.Icons.Default.Check, contentDescription = "Dipilih", tint = TealDark) }
                                            } else null
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(amount, { v -> if (v.length <= 12 && v.all(Char::isDigit)) amount = v },
                                modifier = Modifier.fillMaxWidth(), label = { Text("Nominal minimal Rp200.000") }, singleLine = true)
                            OutlinedTextField(owner, { if (it.length <= 100) owner = it },
                                modifier = Modifier.fillMaxWidth(), label = { Text("Nama pemilik rekening / akun") }, singleLine = true)
                            Text("Ref ID otomatis dari server: nc + 5 angka.", color = Muted, fontSize = 10.sp)
                            Button(
                                enabled = privileged && data.productionEnabled && !working &&
                                    (amount.toLongOrNull()?.let { it in 200_000L..1_000_000_000L } == true) && owner.isNotBlank(),
                                onClick = { scope.launch {
                                    working = true; error = null; result = null
                                    runCatching { repo.createDigiflazzDeposit(amount.toLong(), type, bank, owner) }
                                        .onSuccess { result = it; message = "Tiket deposit berhasil diminta. Ikuti nominal akhir dan catatan transfer." }
                                        .onFailure { error = it.message ?: "Tiket deposit gagal dibuat." }
                                    working = false
                                } }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) { Text(if (working) "Memproses…" else "Buat tiket deposit") }
                            if (!data.productionEnabled) Text("Gerbang Production nonaktif. Tiket belum dapat dibuat.", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                            if (!privileged) Text("Hanya Super Admin atau Developer yang dapat membuat tiket.", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                        }
                    }
                }
                result?.optJSONObject("data")?.let { ticket -> item {
                    val account = ticket.optString("account_no", "-")
                    val finalAmount = ticket.optLong("amount")
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
                        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Instruksi pembayaran", color = Ink, fontWeight = FontWeight.Bold)
                            DepositInfo("Ref ID", result?.optString("ref_id", "-") ?: "-")
                            DepositInfo("Metode", ticket.optString("payment_method", bank))
                            DepositInfo("Bank tujuan", ticket.optString("bank", bank))
                            Text("Nomor rekening / VA", color = Muted, fontSize = 10.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(account, Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
                                OutlinedButton(enabled = account != "-", onClick = {
                                    val clip = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    clip.setPrimaryClip(android.content.ClipData.newPlainText("Nomor rekening", account))
                                    android.widget.Toast.makeText(context, "Nomor rekening disalin", android.widget.Toast.LENGTH_SHORT).show()
                                }) { Text("Salin rekening") }
                            }
                            Text("Jumlah bayar", color = Muted, fontSize = 10.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Rp " + String.format(java.util.Locale("id", "ID"), "%,d", finalAmount).replace(',', '.'), Modifier.weight(1f), color = Ink, fontWeight = FontWeight.SemiBold)
                                OutlinedButton(enabled = finalAmount > 0, onClick = {
                                    val clip = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                    clip.setPrimaryClip(android.content.ClipData.newPlainText("Jumlah bayar", finalAmount.toString()))
                                    android.widget.Toast.makeText(context, "Jumlah bayar disalin", android.widget.Toast.LENGTH_SHORT).show()
                                }) { Text("Salin nominal") }
                            }
                            DepositInfo("Catatan transfer", ticket.optString("notes", "-"))
                        }
                    }
                } }
                item { Text("Riwayat permintaan Deposit Digiflazz", color = Ink, fontWeight = FontWeight.Bold) }
                val history = data.logs.filter { Regex("(?i)nc\\d{5}").containsMatchIn(it.reference) }
                if (history.isEmpty()) item { Text("Belum ada riwayat deposit.", color = Muted, fontSize = 11.sp) }
                items(history, key = { it.id }) { log ->
                    Card(shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
                        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(log.reference, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                            Text("HTTP ${log.httpStatus} • ${log.createdAt} • ${log.durationMs} ms", color = Muted, fontSize = 9.sp)
                            if (log.depositStatus.isNotBlank()) {
                                val statusLabel = when (log.depositStatus) {
                                    "pending" -> "Menunggu verifikasi pembayaran"
                                    "success" -> "Berhasil • saldo Buyer terverifikasi"
                                    "failed" -> if (log.depositFailureStage == "ticket_creation") "Gagal • tiket tidak berhasil dibuat" else "Gagal • pembayaran terverifikasi gagal"
                                    else -> log.depositStatus
                                }
                                Text("Status: $statusLabel", color = if (log.depositStatus == "failed") MaterialTheme.colorScheme.error else TealDark, fontSize = 10.sp)
                                if (log.depositStatus == "pending" && privileged) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        TextButton(enabled = !working, onClick = { statusAction = log.reference to "success" }) {
                                            Text("Tandai berhasil")
                                        }
                                        TextButton(enabled = !working, onClick = { statusAction = log.reference to "failed" }) {
                                            Text("Tandai gagal", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                if (log.depositResolvedAt.isNotBlank()) {
                                    Text("Diverifikasi: ${log.depositResolvedAt}", color = Muted, fontSize = 9.sp)
                                }
                            } else {
                                Text("Status tiket belum tercatat (riwayat lama).", color = Muted, fontSize = 10.sp)
                            }
                            OutlinedButton(
                                onClick = { selectedDepositDetail = log },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 40.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Detail")
                            }
                        }
                    }
                }
            }
        }
        if (snapshot == null && !loading && error == null) Text("Status deposit belum tersedia.", color = Muted)
    }
}

@Composable
private fun DepositInfo(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = Muted, fontSize = 10.sp)
        Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}


private fun copyDepositValue(context: android.content.Context, label: String, value: String) {
    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
    clipboard.setPrimaryClip(android.content.ClipData.newPlainText(label, value))
    android.widget.Toast.makeText(context, label + " disalin", android.widget.Toast.LENGTH_SHORT).show()
}
