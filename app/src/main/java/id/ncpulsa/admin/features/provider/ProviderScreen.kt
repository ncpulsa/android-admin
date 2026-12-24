package id.ncpulsa.admin.features.provider

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.provider.AdminProviderRepository
import id.ncpulsa.admin.data.provider.DigiflazzProviderSnapshot
import id.ncpulsa.admin.data.provider.ProviderCheck
import id.ncpulsa.admin.data.provider.ProviderLog
import kotlinx.coroutines.launch

@Composable
internal fun ProviderScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminProviderRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var snapshot by remember { mutableStateOf<DigiflazzProviderSnapshot?>(null) }
    var loading by remember { mutableStateOf(false) }
    var actionLoading by remember { mutableStateOf(false) }
    var privileged by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var webhookId by remember { mutableStateOf("") }
    var webhookSecret by remember { mutableStateOf("") }
    var confirmProduction by remember { mutableStateOf<Boolean?>(null) }
    var depositAccountType by remember { mutableStateOf("individual") }
    var depositBank by remember { mutableStateOf("Flip") }
    var depositAmount by remember { mutableStateOf("200000") }
    var depositOwner by remember { mutableStateOf("") }
    var depositResult by remember { mutableStateOf<org.json.JSONObject?>(null) }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repo.digiflazzSnapshot() }.onSuccess { snapshot = it }
                .onFailure { error = it.message ?: "Status provider gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) {
        runCatching { repo.currentAdminRole() }.onSuccess { privileged = it == "Super Admin" || it == "Developer" }
    }
    LaunchedEffect(repo, reloadSignal) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        snapshot?.let { data ->
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                item { ProviderOverview(data) }
                if (privileged) item {
                    Card {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Kontrol Mode Production", style = MaterialTheme.typography.titleMedium)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Switch(checked = data.productionEnabled, onCheckedChange = { confirmProduction = it }, enabled = !actionLoading)
                                Spacer(Modifier.width(8.dp))
                                Text(if (data.productionEnabled) "Production aktif" else "Production nonaktif")
                            }
                            Text("Mengaktifkan Production akan mengarahkan transaksi member ke Digiflazz. Server menolak aktivasi bila salah satu pemeriksaan koneksi gagal.", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                        }
                    }
                    Card {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("Konfigurasi Webhook", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(webhookId, { webhookId = it }, modifier = Modifier.fillMaxWidth(),
                                label = { Text("ID Webhook Digiflazz") }, singleLine = true)
                            Button(enabled = !actionLoading && webhookId.matches(Regex("[A-Za-z0-9_-]{4,128}")),
                                onClick = {
                                    scope.launch {
                                        actionLoading = true
                                        runCatching { repo.saveWebhookId(webhookId) }.onSuccess {
                                            message = "ID webhook berhasil disimpan."; webhookId = ""; load()
                                        }.onFailure { error = it.message ?: "ID webhook gagal disimpan." }
                                        actionLoading = false
                                    }
                                }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Simpan ID Webhook", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                            OutlinedTextField(webhookSecret, { if (it.length <= 512) webhookSecret = it },
                                modifier = Modifier.fillMaxWidth(), label = { Text("Secret HMAC baru (32–512 karakter)") },
                                visualTransformation = PasswordVisualTransformation(), singleLine = true)
                            Button(enabled = !actionLoading && webhookSecret.length in 32..512,
                                onClick = {
                                    scope.launch {
                                        actionLoading = true
                                        runCatching { repo.saveWebhookSecret(webhookSecret) }.onSuccess {
                                            message = "Secret webhook tersimpan terenkripsi."; webhookSecret = ""; load()
                                        }.onFailure { error = it.message ?: "Secret webhook gagal disimpan." }
                                        actionLoading = false
                                    }
                                }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Simpan Secret Webhook", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                            OutlinedButton(enabled = !actionLoading && data.callback.webhookIdConfigured,
                                onClick = {
                                    scope.launch {
                                        actionLoading = true
                                        runCatching { repo.pingWebhook() }.onSuccess { message = it; load() }
                                            .onFailure { error = it.message ?: "Ping webhook gagal." }
                                        actionLoading = false
                                    }
                                }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Tes Ping Webhook", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                        }
                    }
                }
                if (privileged) item {
                    Card {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Deposit saldo Digiflazz", style = MaterialTheme.typography.titleMedium)
                            Text("Buat tiket untuk menambah saldo akun Buyer Digiflazz. Ini bukan deposit member NcPulsa.", color = Muted, fontSize = 11.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = depositAccountType == "individual", onClick = {
                                    depositAccountType = "individual"; depositBank = "Flip"; depositResult = null
                                }, label = { Text("Perorangan") })
                                FilterChip(selected = depositAccountType == "company", onClick = {
                                    depositAccountType = "company"; depositBank = "BCA"; depositResult = null
                                }, label = { Text("Perusahaan") })
                            }
                            Text("Metode pembayaran", color = Muted, fontSize = 11.sp)
                            val methods = if (depositAccountType == "individual") listOf("Flip", "ShopeePay") else listOf("BCA", "MANDIRI", "BRI", "BNI")
                            methods.chunked(2).forEach { methodRow ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    methodRow.forEach { method ->
                                        FilterChip(selected = depositBank == method, onClick = { depositBank = method; depositResult = null },
                                            label = { Text(method) })
                                    }
                                }
                            }
                            OutlinedTextField(depositAmount, { value -> if (value.length <= 12 && value.all(Char::isDigit)) depositAmount = value },
                                modifier = Modifier.fillMaxWidth(), label = { Text("Nominal deposit (Rp)") }, singleLine = true)
                            OutlinedTextField(depositOwner, { if (it.length <= 100) depositOwner = it },
                                modifier = Modifier.fillMaxWidth(), label = { Text("Nama pemilik rekening / akun") }, singleLine = true)
                            Text("Minimal deposit Buyer Digiflazz Rp200.000. Ref ID otomatis: nc + 5 angka, contoh nc12345.", color = Muted, fontSize = 10.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(enabled = !actionLoading && (depositAmount.toLongOrNull()?.let { it in 200_000L..1_000_000_000L } == true) &&
                                    depositOwner.isNotBlank(),
                                    onClick = {
                                        scope.launch {
                                            actionLoading = true; error = null; depositResult = null
                                            runCatching { repo.createDigiflazzDeposit(depositAmount.toLong(), depositAccountType, depositBank, depositOwner) }
                                                .onSuccess { result ->
                                                    depositResult = result
                                                    message = "Tiket deposit berhasil diminta. Periksa Ref ID, nominal akhir dan catatan transfer."
                                                }.onFailure { error = it.message ?: "Tiket deposit gagal dibuat." }
                                            actionLoading = false
                                        }
                                    }) { Text(if (actionLoading) "Memproses…" else "Buat tiket deposit") }
                            }
                            depositResult?.optJSONObject("data")?.let { ticket ->
                                InfoCard("Ref ID", depositResult?.optString("ref_id", "-") ?: "-")
                                InfoCard("Metode", ticket.optString("payment_method", depositBank))
                                val accountNo = ticket.optString("account_no", "-")
                                val finalAmount = ticket.optLong("amount")
                                InfoCard("Bank tujuan", ticket.optString("bank", depositBank))
                                Text("Nomor rekening / VA", color = Muted, fontSize = 11.sp)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(accountNo, modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                    OutlinedButton(onClick = {
                                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Nomor rekening", accountNo))
                                        android.widget.Toast.makeText(context, "Nomor rekening disalin", android.widget.Toast.LENGTH_SHORT).show()
                                    }, enabled = accountNo != "-") { Text("Salin") }
                                }
                                Text("Jumlah bayar", color = Muted, fontSize = 11.sp)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Rp " + String.format(java.util.Locale("id", "ID"), "%,d", finalAmount).replace(',', '.'), modifier = Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                    OutlinedButton(onClick = {
                                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Jumlah bayar", finalAmount.toString()))
                                        android.widget.Toast.makeText(context, "Jumlah bayar disalin", android.widget.Toast.LENGTH_SHORT).show()
                                    }, enabled = finalAmount > 0) { Text("Salin") }
                                }
                                InfoCard("Catatan transfer", ticket.optString("notes", "-"))
                                Text("Transfer tepat sesuai nominal akhir dan catatan yang diberikan Digiflazz. Jika permintaan timeout atau hasil belum pasti, periksa Riwayat API sebelum mencoba lagi.", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
                            }
                        }
                    }
                }
                item { SectionTitle("Pemeriksaan koneksi") }
                items(data.status.checks, key = { it.name }) { ProviderCheckRow(it) }
                item { SectionTitle("Webhook callback") }
                item { InfoCard("Kesiapan webhook", if (data.callback.callbackReady) "Siap" else "Belum siap") }
                item { InfoCard("ID webhook", if (data.callback.webhookIdConfigured) "Terkonfigurasi" else "Belum dikonfigurasi") }
                item { InfoCard("Secret webhook", if (data.callback.tokenConfigured) "Terkonfigurasi" else "Belum dikonfigurasi") }
                item { InfoCard("Metode autentikasi", data.callback.authMode) }
                item { SectionTitle("Riwayat callback terbaru") }
                if (data.callback.recent.isEmpty()) item { Text("Belum ada riwayat callback.", color = Muted, fontSize = 11.sp) }
                items(data.callback.recent.take(10), key = { it.id }) { ProviderLogRow(it) }
                item { SectionTitle("Riwayat permintaan provider") }
                if (data.logs.isEmpty()) item { Text("Belum ada riwayat permintaan.", color = Muted, fontSize = 11.sp) }
                items(data.logs.take(15), key = { it.id }) { ProviderLogRow(it) }
                if (!privileged) item { Text("Kontrol Production dan konfigurasi webhook hanya tersedia untuk Super Admin atau Developer.", color = Muted, fontSize = 10.sp) }
            }
        }
        if (snapshot == null && !loading && error == null) Text("Belum ada data provider.", color = Muted)
    }

    confirmProduction?.let { enable ->
        AlertDialog(
            onDismissRequest = { if (!actionLoading) confirmProduction = null },
            title = { Text(if (enable) "Aktifkan Mode Production?" else "Nonaktifkan Mode Production?") },
            text = { Text(if (enable) "Transaksi member akan diarahkan ke Digiflazz Production jika semua pemeriksaan backend lolos. Pastikan API Buyer, relay, dan webhook benar-benar siap." else "Transaksi member tidak lagi menggunakan rute Digiflazz Production setelah perubahan ini.") },
            confirmButton = {
                Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !actionLoading, onClick = {
                    scope.launch {
                        actionLoading = true; error = null
                        runCatching { repo.setProduction(enable) }.onSuccess {
                            message = it; confirmProduction = null; load()
                        }.onFailure { error = it.message ?: "Mode Production gagal diubah." }
                        actionLoading = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = if (enable) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)) {
                    Text(if (actionLoading) "Memproses..." else if (enable) "Ya, Aktifkan" else "Ya, Nonaktifkan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            },
            dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !actionLoading, onClick = { confirmProduction = null }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
        )
    }
}

@Composable private fun ProviderOverview(data: DigiflazzProviderSnapshot) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Digiflazz Buyer API", Modifier.weight(1f), color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(data.status.state.uppercase(), color = if (data.status.primaryRouteActive) TealDark else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text(data.status.message, color = Ink, fontSize = 12.sp)
            InfoLine("Mode Production", if (data.productionEnabled) "Aktif" else "Nonaktif")
            InfoLine("Koneksi siap", if (data.status.connectionReady) "Ya" else "Tidak")
            InfoLine("Rute transaksi aktif", if (data.status.primaryRouteActive) "Ya" else "Tidak")
            InfoLine("Username API Buyer", data.username.ifBlank { "-" })
            InfoLine("Kredensial", if (data.credentialsConfigured) "Tersimpan (rahasia disembunyikan)" else "Belum lengkap")
            InfoLine("Terakhir diperiksa", data.status.checkedAt.ifBlank { "-" })
        }
    }
}
@Composable private fun ProviderCheckRow(check: ProviderCheck) {
    val label = when (check.name) {
        "workerProductionGate" -> "Gerbang Production Worker"
        "apiBuyerCredentials" -> "Kredensial API Buyer"
        "relayUrlConfigured" -> "URL relay"
        "relaySecretConfigured" -> "Secret relay"
        "relayHealthy" -> "Kesehatan relay"
        "webhookSecret" -> "Secret webhook"
        "webhookId" -> "ID webhook"
        else -> check.name
    }
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = Ink, fontSize = 12.sp)
        Text(if (check.passed) "LULUS" else "BELUM", color = if (check.passed) TealDark else MaterialTheme.colorScheme.error, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
    HorizontalDivider(color = Line)
}
@Composable private fun InfoCard(label: String, value: String) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(12.dp)) { Text(label, color = Muted, fontSize = 10.sp); Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
    }
}
@Composable private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Muted, fontSize = 10.sp); Text(value, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}
@Composable private fun SectionTitle(value: String) { Text(value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
@Composable private fun ProviderLogRow(item: ProviderLog) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(10.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(item.reference.ifBlank { item.status }, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("HTTP " + item.httpStatus + " • " + item.createdAt, color = Muted, fontSize = 9.sp)
        }
    }
}
