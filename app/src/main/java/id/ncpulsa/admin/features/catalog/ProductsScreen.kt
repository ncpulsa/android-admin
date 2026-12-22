package id.ncpulsa.admin.features.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.catalog.AdminCatalogPage
import id.ncpulsa.admin.data.catalog.AdminCatalogRepository
import id.ncpulsa.admin.data.catalog.AdminProduct
import id.ncpulsa.admin.data.catalog.AdminCategory
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun ProductsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminCatalogRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<AdminCatalogPage<AdminProduct>?>(null) }
    var categories by remember { mutableStateOf<List<AdminCategory>>(emptyList()) }
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var dialogOpen by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<AdminProduct?>(null) }
    var name by remember { mutableStateOf("") }
    var categoryId by remember { mutableStateOf("") }
    var cost by remember { mutableStateOf("") }
    var selling by remember { mutableStateOf("") }
    var sku by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var pricingMode by remember { mutableStateOf("automatic") }
    var status by remember { mutableStateOf("active") }
    var productType by remember { mutableStateOf("prepaid") }
    var identityRequired by remember { mutableStateOf(false) }

    fun load(offset: Int = 0) {
        scope.launch {
            loading = true; error = null
            runCatching { repo.products(offset = offset) }.onSuccess { page = it }
                .onFailure { error = it.message ?: "Produk gagal dimuat." }
            runCatching { repo.categories(100, 0) }.onSuccess { categories = it.items }
            loading = false
        }
    }
    LaunchedEffect(repo, reloadSignal) { load(page?.offset ?: 0) }

    val filtered = page?.items.orEmpty().filter {
        query.isBlank() || listOf(it.name, it.sku, it.brand, it.categoryName).any { value -> value.contains(query, true) }
    }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Button(onClick = {
            selected = null; name = ""; categoryId = categories.firstOrNull()?.id.orEmpty()
            cost = "0"; selling = "0"; sku = ""; brand = ""; pricingMode = "automatic"
            status = "active"; productType = "prepaid"; identityRequired = false; dialogOpen = true
        }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = categories.isNotEmpty()) { Text("Tambah Produk", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Cari produk") }, placeholder = { Text("Nama, SKU, merek, kategori") })
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 8.dp)) {
            if (!loading && filtered.isEmpty() && error == null) item { Text("Tidak ada produk pada halaman ini.", color = Muted) }
            items(filtered, key = { it.id }) { item ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.name, Modifier.weight(1f), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(if (item.status == "active") "AKTIF" else "NONAKTIF", color = if (item.status == "active") TealDark else Muted, fontSize = 9.sp)
                        }
                        Text(listOf(item.brand, item.categoryName, item.productType).filter { it.isNotBlank() }.joinToString(" • "), color = Muted, fontSize = 10.sp)
                        Text("Harga efektif: " + rupiah(item.effectivePrice), color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("Modal: " + rupiah(item.costPrice) + " • Margin: " + rupiah(item.margin), color = Muted, fontSize = 10.sp)
                        if (item.sku.isNotBlank()) Text("SKU: " + item.sku, color = Muted, fontSize = 9.sp)
                        Text("Mode: " + item.pricingMode + " • Provider: " + if (item.providerActive) "aktif" else "nonaktif", color = Muted, fontSize = 9.sp)
                        if (item.availability.isNotBlank() || item.stock.isNotBlank()) Text("Ketersediaan: " + item.availability + " " + item.stock, color = Muted, fontSize = 9.sp)
                        if (item.requiresIdentityVerification) Text("Memerlukan verifikasi identitas", color = TealDark, fontSize = 10.sp)
                        OutlinedButton(onClick = {
                            selected = item; name = item.name; categoryId = item.categoryId
                            cost = item.costPrice.toString(); selling = item.sellingPrice.toString()
                            sku = item.sku; brand = item.brand; pricingMode = item.pricingMode
                            status = item.status; productType = item.productType
                            identityRequired = item.requiresIdentityVerification; dialogOpen = true
                        }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Ubah Produk", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { load(((page?.offset ?: 0) - 10).coerceAtLeast(0)) }, enabled = !loading && (page?.offset ?: 0) > 0) { Text("Sebelumnya", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            Text("10 produk per halaman", color = Muted, fontSize = 10.sp)
            Button(modifier = Modifier.heightIn(min = 48.dp), onClick = { load((page?.offset ?: 0) + 10) }, enabled = !loading && (page?.items?.size ?: 0) == 10) { Text("Berikutnya", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        }
    }

    if (dialogOpen) {
        Dialog(
            onDismissRequest = { if (!saving) dialogOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.94f).heightIn(max = 680.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                tonalElevation = 8.dp
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        if (selected == null) "Tambah Produk" else "Ubah Produk",
                        color = Ink,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    HorizontalDivider(color = Teal.copy(alpha = 0.22f))
                    Column(
                        modifier = Modifier.weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = name, onValueChange = { name = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Nama produk") }, singleLine = true
                        )
                        Text("Kategori", color = Ink, fontWeight = FontWeight.SemiBold)
                        var categoryMenuOpen by remember { mutableStateOf(false) }
                        Box(Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { categoryMenuOpen = true },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                            ) {
                                Text(
                                    categories.firstOrNull { it.id == categoryId }?.name ?: "Pilih kategori",
                                    modifier = Modifier.weight(1f),
                                    color = Ink
                                )
                                Text("⌄", color = TealDark)
                            }
                            DropdownMenu(
                                expanded = categoryMenuOpen,
                                onDismissRequest = { categoryMenuOpen = false },
                                modifier = Modifier.heightIn(max = 300.dp)
                            ) {
                                categories.forEach { category ->
                                    DropdownMenuItem(
                                        text = { Text(category.name) },
                                        onClick = {
                                            categoryId = category.id
                                            categoryMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = cost, onValueChange = { cost = it.filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Harga modal (Rp)") }, singleLine = true
                        )
                        OutlinedTextField(
                            value = selling, onValueChange = { selling = it.filter(Char::isDigit) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Harga jual (Rp)") }, singleLine = true
                        )
                        if (selected == null) OutlinedTextField(
                            value = sku, onValueChange = { sku = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("SKU provider (opsional)") }, singleLine = true
                        )
                        OutlinedTextField(
                            value = brand, onValueChange = { brand = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Merek") }, singleLine = true
                        )
                        Text("Mode harga", color = Ink, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            listOf("automatic" to "Otomatis", "manual" to "Manual").forEach { (value, label) ->
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = pricingMode == value,
                                        onClick = { pricingMode = value },
                                        colors = RadioButtonDefaults.colors(selectedColor = Teal)
                                    )
                                    Text(label, color = Ink)
                                }
                            }
                        }
                        Text("Status produk", color = Ink, fontWeight = FontWeight.SemiBold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            listOf("active" to "Aktif", "inactive" to "Nonaktif").forEach { (value, label) ->
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = status == value,
                                        onClick = { status = value },
                                        colors = RadioButtonDefaults.colors(selectedColor = Teal)
                                    )
                                    Text(label, color = Ink)
                                }
                            }
                        }
                        if (selected == null) {
                            Text("Jenis produk", color = Ink, fontWeight = FontWeight.SemiBold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                listOf("prepaid" to "Prabayar", "postpaid" to "Pascabayar").forEach { (value, label) ->
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = productType == value,
                                            onClick = { productType = value },
                                            colors = RadioButtonDefaults.colors(selectedColor = Teal)
                                        )
                                        Text(label, color = Ink)
                                    }
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = identityRequired,
                                onCheckedChange = { identityRequired = it },
                                colors = CheckboxDefaults.colors(checkedColor = Teal)
                            )
                            Text("Wajib verifikasi identitas", color = Ink)
                        }
                    }
                    val costValue = cost.toLongOrNull()
                    val sellingValue = selling.toLongOrNull()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            enabled = !saving,
                            onClick = { dialogOpen = false }
                        ) { Text("Batal", color = TealDark) }
                        Button(
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                            enabled = !saving && name.isNotBlank() && categoryId.isNotBlank() &&
                                costValue != null && sellingValue != null &&
                                costValue >= 0 && sellingValue >= costValue,
                            colors = ButtonDefaults.buttonColors(containerColor = Teal),
                            onClick = {
                                scope.launch {
                                    saving = true
                                    runCatching {
                                        if (selected == null) repo.createProduct(
                                            name, categoryId, costValue!!, sellingValue!!,
                                            sku, brand, pricingMode, status, productType, identityRequired
                                        ) else repo.updateProduct(
                                            selected!!, name, categoryId, costValue!!,
                                            sellingValue!!, brand, pricingMode, status, identityRequired
                                        )
                                    }.onSuccess {
                                        message = "Produk berhasil disimpan."
                                        dialogOpen = false
                                        load(page?.offset ?: 0)
                                    }.onFailure {
                                        error = it.message ?: "Produk gagal disimpan."
                                    }
                                    saving = false
                                }
                            }
                        ) {
                            Text(if (saving) "Menyimpan..." else "Simpan", maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

private fun rupiah(value: Long) = "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(value)
