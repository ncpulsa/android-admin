package id.ncpulsa.admin.features.catalog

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
import id.ncpulsa.admin.data.catalog.AdminCatalogPage
import id.ncpulsa.admin.data.catalog.AdminCatalogRepository
import id.ncpulsa.admin.data.catalog.AdminProduct
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun ProductsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminCatalogRepository(context) }
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<AdminCatalogPage<AdminProduct>?>(null) }
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    fun load(offset: Int = 0) { scope.launch {
        loading = true; error = null
        runCatching { repo.products(offset = offset) }.onSuccess { page = it }
            .onFailure { error = it.message ?: "Produk gagal dimuat." }
        loading = false
    } }
    LaunchedEffect(repo) { load() }
    val filtered = page?.items.orEmpty().filter { query.isBlank() || listOf(it.name,it.sku,it.brand,it.categoryId).any { v -> v.contains(query,true) } }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Text("Produk", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold); Text("Katalog produk dan harga efektif • hanya baca", color = Muted, fontSize = 10.sp) }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp)
            else TextButton(onClick = { load(page?.offset ?: 0) }) { Text("Muat ulang", color = TealDark) }
        }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Cari produk") }, placeholder = { Text("Nama, SKU, merek, kategori") })
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 8.dp)) {
            if (!loading && filtered.isEmpty() && error == null) item { Text("Tidak ada produk pada halaman ini.", color = Muted) }
            items(filtered, key = { it.id }) { ProductCard(it) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { load(((page?.offset ?: 0)-50).coerceAtLeast(0)) }, enabled = !loading && (page?.offset ?: 0)>0) { Text("Sebelumnya") }
            Text("50 produk per halaman", color = Muted, fontSize = 10.sp)
            Button(onClick = { load((page?.offset ?: 0)+50) }, enabled = !loading && (page?.items?.size ?: 0)==50) { Text("Berikutnya") }
        }
    }
}
@Composable private fun ProductCard(item: AdminProduct) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.name, Modifier.weight(1f), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(if(item.status=="active") "AKTIF" else "NONAKTIF", color = if(item.status=="active") TealDark else Muted, fontSize = 9.sp)
            }
            Text(listOf(item.brand,item.categoryId,item.productType).filter { it.isNotBlank() }.joinToString(" • "), color = Muted, fontSize = 10.sp)
            Text("Harga efektif: ${rupiah(item.effectivePrice)}", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Modal: ${rupiah(item.costPrice)} • Margin: ${rupiah(item.margin)}", color = Muted, fontSize = 10.sp)
            if(item.sku.isNotBlank()) Text("SKU: ${item.sku}", color = Muted, fontSize = 9.sp)
            Text("Mode: ${item.pricingMode} • Provider: ${if(item.providerActive) "aktif" else "nonaktif"}", color = Muted, fontSize = 9.sp)
            if(item.availability.isNotBlank() || item.stock.isNotBlank()) Text("Ketersediaan: ${item.availability} ${item.stock}".trim(), color = Muted, fontSize = 9.sp)
            if(item.requiresIdentityVerification) Text("Memerlukan verifikasi identitas", color = TealDark, fontSize = 10.sp)
        }
    }
}
private fun rupiah(value: Long) = "Rp " + NumberFormat.getIntegerInstance(Locale("id","ID")).format(value)
