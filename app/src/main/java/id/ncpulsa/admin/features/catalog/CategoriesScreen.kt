package id.ncpulsa.admin.features.catalog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.catalog.AdminCatalogPage
import id.ncpulsa.admin.data.catalog.AdminCatalogRepository
import id.ncpulsa.admin.data.catalog.AdminCategory
import kotlinx.coroutines.launch

@Composable
internal fun CategoriesScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminCatalogRepository(context) }
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<AdminCatalogPage<AdminCategory>?>(null) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var isSuperAdmin by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<AdminCategory?>(null) }
    var name by remember { mutableStateOf("") }
    var slug by remember { mutableStateOf("") }
    var icon by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf("0") }
    var status by remember { mutableStateOf("active") }

    fun load(offset: Int = 0) {
        scope.launch {
            loading = true; error = null
            runCatching { repo.categories(offset = offset) }.onSuccess { page = it }
                .onFailure { error = it.message ?: "Kategori gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) {
        runCatching { repo.currentAdminRole() }.onSuccess { isSuperAdmin = it == "Super Admin" }
        load()
    }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Kategori", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Ubah nama, slug, ikon, urutan, dan status kategori", color = Muted, fontSize = 10.sp)
            }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp)
            else TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { load(page?.offset ?: 0) }) { Text("Muat ulang", color = TealDark, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!loading && page?.items.isNullOrEmpty() && error == null) item { Text("Belum ada kategori.", color = Muted) }
            items(page?.items.orEmpty(), key = { it.id }) { item ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.name, Modifier.weight(1f), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text(if (item.status == "active") "AKTIF" else "NONAKTIF", color = if (item.status == "active") TealDark else Muted, fontSize = 9.sp)
                        }
                        Text("Slug: " + item.slug, color = Muted, fontSize = 10.sp)
                        Text("Urutan: " + item.sortOrder + " • Ikon: " + item.icon.ifBlank { "-" }, color = Muted, fontSize = 10.sp)
                        OutlinedButton(onClick = {
                            selected = item; name = item.name; slug = item.slug; icon = item.icon
                            sortOrder = item.sortOrder.toString(); status = item.status
                        }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Ubah Kategori", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { load(((page?.offset ?: 0) - 10).coerceAtLeast(0)) }, enabled = !loading && (page?.offset ?: 0) > 0) { Text("Sebelumnya", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            Text("10 kategori per halaman", color = Muted, fontSize = 10.sp)
            Button(modifier = Modifier.heightIn(min = 48.dp), onClick = { load((page?.offset ?: 0) + 10) }, enabled = !loading && (page?.items?.size ?: 0) == 10) { Text("Berikutnya", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        }
    }
    selected?.let { target ->
        AlertDialog(
            onDismissRequest = { if (!saving) selected = null },
            title = { Text("Ubah kategori") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Nama") }, singleLine = true)
                    OutlinedTextField(slug, { slug = it.lowercase().replace(" ", "-") }, label = { Text("Slug (huruf kecil, angka, tanda hubung)") }, singleLine = true)
                    OutlinedTextField(icon, { icon = it }, label = { Text("Ikon") }, singleLine = true)
                    OutlinedTextField(sortOrder, { sortOrder = it.filter(Char::isDigit) }, label = { Text("Urutan") }, singleLine = true)
                    if (isSuperAdmin) {
                        listOf("active", "inactive").forEach { value ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = status == value, onClick = { status = value }); Text(value)
                            }
                        }
                    } else Text("Hanya Super Admin yang dapat mengubah status kategori.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                val order = sortOrder.toIntOrNull()
                Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving && name.isNotBlank() && slug.matches(Regex("[a-z0-9]+(?:-[a-z0-9]+)*")) && order != null,
                    onClick = {
                        scope.launch {
                            saving = true
                            runCatching { repo.updateCategory(target, name, slug, icon, order!!, if (isSuperAdmin) status else null) }
                                .onSuccess { message = "Kategori berhasil diperbarui."; selected = null; load(page?.offset ?: 0) }
                                .onFailure { error = it.message ?: "Kategori gagal diperbarui." }
                            saving = false
                        }
                    }) { Text(if (saving) "Menyimpan..." else "Simpan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            },
            dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = { selected = null }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
        )
    }
}
