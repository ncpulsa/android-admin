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
import id.ncpulsa.admin.LocalAdminReloadSignal
import kotlinx.coroutines.launch

/**
 * Safe, read-only testing screen.
 *
 * This screen intentionally has no submit/order/inquiry action. Preview only reads
 * member wallet and product pricing; it must never reserve/debit a wallet or call
 * the Digiflazz transaction/inquiry endpoints.
 */
@Composable
internal fun LiveTestingScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminFinanceRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var members by remember { mutableStateOf<List<LiveTestMember>>(emptyList()) }
    var products by remember { mutableStateOf<List<LiveTestProduct>>(emptyList()) }
    var member by remember { mutableStateOf<LiveTestMember?>(null) }
    var product by remember { mutableStateOf<LiveTestProduct?>(null) }
    var quote by remember { mutableStateOf<LiveTestQuote?>(null) }
    var loading by remember { mutableStateOf(false) }
    var previewLoading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun load() {
        scope.launch {
            loading = true
            error = null
            runCatching { repo.liveOptions() }.onSuccess {
                members = it.first
                products = it.second
            }.onFailure {
                error = it.message ?: "Pilihan preview gagal dimuat."
            }
            loading = false
        }
    }
    LaunchedEffect(repo, reloadSignal) { load() }

    Column(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Mode aman aktif", style = MaterialTheme.typography.titleSmall)
                Text(
                    "Pengiriman order, inquiry provider, reservasi transaksi, dan pemotongan saldo dinonaktifkan pada aplikasi ini. " +
                        "Halaman hanya membaca pilihan member/produk dan menghitung preview harga.",
                    fontSize = 12.sp
                )
            }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }

        Text("Pilih member", style = MaterialTheme.typography.titleSmall)
        LazyColumn(
            Modifier.weight(0.65f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            items(members, key = { it.id }) { m ->
                Card(
                    Modifier.fillMaxWidth().clickable {
                        member = m
                        quote = null
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (member?.id == m.id)
                            MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(Modifier.padding(9.dp)) {
                        Text(m.name.ifBlank { m.username }, fontSize = 12.sp)
                        Text("@" + m.username + " • saldo " + financeRupiah(m.balance), fontSize = 10.sp)
                    }
                }
            }
        }

        Text("Pilih produk", style = MaterialTheme.typography.titleSmall)
        LazyColumn(
            Modifier.weight(0.65f),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            items(products, key = { it.id }) { p ->
                Card(
                    Modifier.fillMaxWidth().clickable {
                        product = p
                        quote = null
                    },
                    colors = CardDefaults.cardColors(
                        containerColor = if (product?.id == p.id)
                            MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(Modifier.padding(9.dp)) {
                        Text(p.name, fontSize = 12.sp)
                        Text(
                            p.code + " • " + p.type + " • harga " + financeRupiah(p.sellingPrice),
                            fontSize = 10.sp
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                val selectedMember = member
                val selectedProduct = product
                if (selectedMember == null || selectedProduct == null) {
                    error = "Pilih member dan produk terlebih dahulu."
                } else {
                    scope.launch {
                        previewLoading = true
                        error = null
                        quote = null
                        runCatching { repo.preview(selectedMember.id, selectedProduct.code) }
                            .onSuccess { quote = it }
                            .onFailure { error = it.message ?: "Preview gagal dihitung." }
                        previewLoading = false
                    }
                }
            },
            enabled = !previewLoading && member != null && product != null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            if (previewLoading) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
            } else {
                Text("Hitung", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
        }

        quote?.let { q ->
            FinanceInfoCard(
                "Hasil Preview (Baca-Saja)",
                listOf(
                    "Produk" to q.productName,
                    "Kode" to q.productCode,
                    "Harga modal" to financeRupiah(q.cost),
                    "Harga jual" to financeRupiah(q.selling),
                    "Perkiraan laba" to financeRupiah(q.profit),
                    "Saldo member" to financeRupiah(q.balance),
                    "Saldo mencukupi" to if (q.sufficient) "Ya" else "Tidak"
                ),
                "Tidak ada transaksi dibuat, tidak ada request ke provider, dan saldo tidak berubah."
            )
        }
    }
}
