package id.ncpulsa.admin.features.catalog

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
import id.ncpulsa.admin.data.catalog.AdminCatalogRepository
import id.ncpulsa.admin.data.catalog.AdminPricingRule
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun PricingScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminCatalogRepository(context) }
    val scope = rememberCoroutineScope()
    var rules by remember { mutableStateOf<List<AdminPricingRule>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var dialog by remember { mutableStateOf(false) }
    var scopeType by remember { mutableStateOf("default") }
    var target by remember { mutableStateOf("") }
    var level by remember { mutableStateOf("agen") }
    var markupType by remember { mutableStateOf("fixed") }
    var value by remember { mutableStateOf("0") }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repo.pricingRules() }.onSuccess { rules = it }
                .onFailure { error = it.message ?: "Aturan harga gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Aturan Harga", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Kelola markup dan prioritas harga", color = Muted, fontSize = 10.sp)
            }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp)
            else TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = ::load) { Text("Muat ulang", color = Teal, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        }
        Button(onClick = { scopeType = "default"; target = ""; level = "agen"; markupType = "fixed"; value = "0"; dialog = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Atur Harga", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        Text("Prioritas backend: harga khusus member, level, produk, kategori, merek, lalu default. Aturan dengan cakupan dan target sama akan diganti saat disimpan.", color = Muted, fontSize = 10.sp)
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!loading && rules.isEmpty() && error == null) item { Text("Belum ada aturan harga tersimpan.", color = Muted) }
            items(rules, key = { it.id }) { item ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = androidx.compose.foundation.BorderStroke(1.dp, Line)) {
                    Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.scope.uppercase(), color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("Target: " + item.scopeId.ifBlank { item.level.ifBlank { "Semua" } }, color = Muted, fontSize = 10.sp)
                        Text("Markup: " + item.markupType + " • " + formatMarkup(item), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("Diperbarui: " + item.updatedAt, color = Muted, fontSize = 9.sp)
                    }
                }
            }
        }
    }

    if (dialog) AlertDialog(
        onDismissRequest = { if (!saving) dialog = false },
        title = { Text("Aturan harga") },
        text = {
            Column(Modifier.heightIn(max = 500.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Cakupan")
                listOf("default", "level", "product", "category", "brand").forEach { value ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = scopeType == value, onClick = { scopeType = value }); Text(value)
                    }
                }
                if (scopeType == "level") {
                    OutlinedTextField(level, { level = it.lowercase() }, label = { Text("Level member") }, singleLine = true)
                } else if (scopeType in setOf("product", "category", "brand")) {
                    OutlinedTextField(target, { target = it }, label = { Text(if (scopeType == "brand") "Nama merek (persis)" else "ID " + scopeType) }, singleLine = true)
                }
                Text("Jenis markup")
                listOf("fixed", "percent", "manual").forEach { value ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = markupType == value, onClick = { markupType = value }); Text(value)
                    }
                }
                OutlinedTextField(value, { value = it.filter(Char::isDigit) }, label = { Text(if (markupType == "percent") "Persentase" else "Nilai rupiah") }, singleLine = true)
                Text("fixed = tambahan dari modal; percent = persentase dari modal; manual = harga jual final.", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            val amount = value.toLongOrNull()
            Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving && amount != null && amount in 0..1_000_000_000L &&
                (scopeType == "default" || (scopeType == "level" && level.isNotBlank()) || (scopeType !in setOf("default", "level") && target.isNotBlank())),
                onClick = {
                    scope.launch {
                        saving = true
                        runCatching { repo.savePricingRule(scopeType, target, level, markupType, amount!!) }
                            .onSuccess { message = "Aturan harga berhasil disimpan."; dialog = false; load() }
                            .onFailure { error = it.message ?: "Aturan harga gagal disimpan." }
                        saving = false
                    }
                }) { Text(if (saving) "Menyimpan..." else "Simpan Aturan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        },
        dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = { dialog = false }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
    )
}

private fun formatMarkup(item: AdminPricingRule): String =
    if (item.markupType == "percent") item.markupValue.toString() + "%"
    else "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(item.markupValue)
