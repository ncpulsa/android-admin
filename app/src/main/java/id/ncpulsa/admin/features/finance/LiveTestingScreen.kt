package id.ncpulsa.admin.features.finance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.finance.*
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.UUID

@Composable
internal fun LiveTestingScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminFinanceRepository(context) }
    val scope = rememberCoroutineScope()
    var members by remember { mutableStateOf<List<LiveTestMember>>(emptyList()) }
    var products by remember { mutableStateOf<List<LiveTestProduct>>(emptyList()) }
    var member by remember { mutableStateOf<LiveTestMember?>(null) }
    var product by remember { mutableStateOf<LiveTestProduct?>(null) }
    var quote by remember { mutableStateOf<LiveTestQuote?>(null) }
    var destination by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<JSONObject?>(null) }
    var pendingRequestId by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var previewLoading by remember { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }
    var confirmingSubmit by remember { mutableStateOf(false) }
    var inquiryLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repo.liveOptions() }.onSuccess {
                members = it.first; products = it.second
            }.onFailure { error = it.message ?: "Pilihan testing gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FinanceHeader("Testing Live", "Preview, transaksi uji prabayar, dan inquiry PLN pascabayar", loading, ::load)
        Text("Transaksi Live benar-benar memotong saldo member dan mengirim order ke Digiflazz Production. Gunakan akun uji dan nomor tujuan yang benar.", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        Text("Pilih member", style = MaterialTheme.typography.titleSmall)
        LazyColumn(Modifier.weight(0.65f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            items(members.take(100), key = { it.id }) { m ->
                Card(Modifier.fillMaxWidth().clickable {
                    member = m; quote = null; result = null; pendingRequestId = null
                }, colors = CardDefaults.cardColors(containerColor = if (member?.id == m.id) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(9.dp)) {
                        Text(m.name.ifBlank { m.username }, fontSize = 12.sp)
                        Text("@" + m.username + " • saldo " + financeRupiah(m.balance), fontSize = 10.sp)
                    }
                }
            }
        }
        Text("Pilih produk", style = MaterialTheme.typography.titleSmall)
        LazyColumn(Modifier.weight(0.65f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            items(products.take(100), key = { it.id }) { p ->
                Card(Modifier.fillMaxWidth().clickable {
                    product = p; quote = null; result = null; pendingRequestId = null
                }, colors = CardDefaults.cardColors(containerColor = if (product?.id == p.id) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(9.dp)) {
                        Text(p.name, fontSize = 12.sp)
                        Text(p.code + " • " + p.type + " • harga " + financeRupiah(p.sellingPrice), fontSize = 10.sp)
                    }
                }
            }
        }
        OutlinedTextField(destination, { destination = it.filter { ch -> ch.isLetterOrDigit() || ch in ".+-" }.take(40) },
            modifier = Modifier.fillMaxWidth(), label = { Text(if (product?.type == "postpaid") "ID pelanggan PLN (5–30 digit)" else "Nomor tujuan") }, singleLine = true)
        Button(onClick = {
            val m = member; val p = product
            if (m == null || p == null) error = "Pilih member dan produk terlebih dahulu."
            else scope.launch {
                previewLoading = true; error = null; quote = null; result = null
                runCatching { repo.preview(m.id, p.code) }.onSuccess { quote = it }
                    .onFailure { error = it.message ?: "Preview gagal dihitung." }
                previewLoading = false
            }
        }, enabled = !previewLoading && member != null && product != null, modifier = Modifier.fillMaxWidth()) {
            if (previewLoading) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp) else Text("Hitung Preview")
        }
        quote?.let { q ->
            FinanceInfoCard("Hasil Preview", listOf(
                "Produk" to q.productName, "Kode" to q.productCode,
                "Harga modal" to financeRupiah(q.cost), "Harga jual" to financeRupiah(q.selling),
                "Perkiraan laba" to financeRupiah(q.profit), "Saldo member" to financeRupiah(q.balance),
                "Saldo mencukupi" to if (q.sufficient) "Ya" else "Tidak"
            ), "Preview tidak mengubah saldo dan tidak mengirim order.")
        }
        val isPlnPostpaid = product?.type == "postpaid" &&
            (product?.name.orEmpty() + " " + product?.brand.orEmpty() + " " + product?.code.orEmpty()).contains("pln", ignoreCase = true)
        if (isPlnPostpaid) {
            OutlinedButton(enabled = !inquiryLoading && product != null && destination.matches(Regex("[0-9]{5,30}")),
                onClick = {
                    scope.launch {
                        inquiryLoading = true; error = null; result = null
                        runCatching { repo.plnInquiry(product!!.code, destination) }.onSuccess {
                            result = it; message = if (it.optBoolean("ok")) "Inquiry berhasil." else "Inquiry selesai; periksa status respons provider."
                        }.onFailure { error = it.message ?: "Inquiry PLN gagal." }
                        inquiryLoading = false
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text(if (inquiryLoading) "Mengirim inquiry..." else "Inquiry PLN Pascabayar") }
        } else if (product?.type == "prepaid") {
            Button(enabled = !submitting && quote?.sufficient == true && destination.matches(Regex("[0-9A-Za-z.+-]{5,40}")) && product != null && member != null,
                onClick = { confirmingSubmit = true }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text("Kirim Transaksi Live")
            }
        } else if (product?.type == "postpaid") {
            Text("Inquiry otomatis di APK ini hanya mendukung produk PLN. Produk pascabayar lain belum memiliki endpoint inquiry yang terverifikasi.", color = MaterialTheme.colorScheme.error, fontSize = 10.sp)
        }
        result?.let { response ->
            val tx = response.optJSONObject("transaction")
            val diagnostics = response.optJSONObject("diagnostics")
            FinanceInfoCard("Hasil operasi", listOf(
                "Berhasil diterima API" to response.optBoolean("ok").toString(),
                "Status transaksi" to tx?.optString("status", response.optString("status")).orEmpty(),
                "ID transaksi" to tx?.optString("provider_ref", response.optString("idrx")).orEmpty(),
                "Tahap" to diagnostics?.optString("stage", response.optString("action")).orEmpty(),
                "HTTP provider" to diagnostics?.optInt("httpStatus", response.optInt("httpStatus")).toString(),
                "Status provider" to diagnostics?.optString("providerStatus", response.optJSONObject("parsed")?.optString("status").orEmpty()).orEmpty(),
                "Pesan" to response.optString("message", tx?.optString("provider_message").orEmpty())
            ), "Periksa status transaksi dan saldo member sebelum mengulang. ID permintaan Live yang sama digunakan kembali bila request belum mendapat kepastian.")
        }
    }

    if (confirmingSubmit) AlertDialog(
        onDismissRequest = { if (!submitting) confirmingSubmit = false },
        title = { Text("Konfirmasi transaksi Production") },
        text = {
            Text("Member: " + (member?.username ?: "-") + "\nProduk: " + (product?.name ?: "-") +
                "\nTujuan: " + destination + "\nNominal debit: " + financeRupiah(quote?.selling ?: 0) +
                "\n\nTransaksi ini akan memotong saldo member dan mengirim order nyata ke Digiflazz. Pastikan Anda memiliki izin dan menggunakan akun/nomor uji.")
        },
        confirmButton = {
            Button(enabled = !submitting, onClick = {
                scope.launch {
                    submitting = true; error = null; message = null
                    val requestId = pendingRequestId ?: UUID.randomUUID().toString().also { pendingRequestId = it }
                    runCatching { repo.submitLiveTest(member!!.id, product!!.code, destination, requestId) }
                        .onSuccess {
                            result = it; confirmingSubmit = false; pendingRequestId = null; quote = null
                            message = if (it.optBoolean("duplicate")) "ID pengujian yang sama sudah diproses; tidak ada order provider baru." else "Respons transaksi Live diterima."
                        }.onFailure {
                            error = it.message ?: "Transaksi Live belum terkonfirmasi. Jika mencoba lagi, ID idempotensi yang sama akan digunakan."
                        }
                    submitting = false
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text(if (submitting) "Mengirim..." else "Ya, Kirim Order Nyata")
            }
        },
        dismissButton = { TextButton(enabled = !submitting, onClick = { confirmingSubmit = false }) { Text("Batal") } }
    )
}
