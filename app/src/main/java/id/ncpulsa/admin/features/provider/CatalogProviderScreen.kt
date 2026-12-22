package id.ncpulsa.admin.features.provider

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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.provider.AdminProviderRepository
import id.ncpulsa.admin.data.provider.CatalogProviderInfo
import id.ncpulsa.admin.data.provider.ProviderLog
import kotlinx.coroutines.launch

@Composable
internal fun CatalogProviderScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminProviderRepository(context) }
    val scope = rememberCoroutineScope()
    var info by remember { mutableStateOf<CatalogProviderInfo?>(null) }
    var logs by remember { mutableStateOf<List<ProviderLog>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var syncing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var username by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var confirmSync by remember { mutableStateOf(false) }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repo.catalogSnapshot() }.onSuccess {
                info = it.first; logs = it.second
                if (username.isBlank()) username = it.first.username
            }.onFailure { error = it.message ?: "Informasi katalog gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("API Katalog Digiflazz", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Kredensial aman dan sinkronisasi daftar harga", color = Muted, fontSize = 10.sp)
            }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp)
            else TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = ::load) { Text("Muat ulang", color = TealDark, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        info?.let { data ->
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                item {
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("Kredensial API Katalog", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Username: " + data.username.ifBlank { "-" }, color = Ink, fontSize = 12.sp)
                            Text("API Key: " + if (data.configured) "Tersimpan dan terenkripsi" else "Belum dikonfigurasi", color = if (data.configured) TealDark else Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("Mode: " + data.mode + " • Endpoint: " + data.endpoint, color = Muted, fontSize = 9.sp)
                        }
                    }
                }
                item {
                    Card {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Ubah kredensial", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(username, { username = it }, modifier = Modifier.fillMaxWidth(),
                                label = { Text("Username API Buyer") }, singleLine = true)
                            OutlinedTextField(apiKey, { if (it.length <= 256) apiKey = it }, modifier = Modifier.fillMaxWidth(),
                                label = { Text("API Key baru (kosong = tidak berubah)") },
                                visualTransformation = PasswordVisualTransformation(), singleLine = true)
                            Button(enabled = !saving && username.matches(Regex("[A-Za-z0-9_.-]{3,100}")) && (apiKey.isBlank() || apiKey.length >= 8),
                                onClick = {
                                    scope.launch {
                                        saving = true; error = null
                                        runCatching { repo.saveCatalogCredentials(username, apiKey) }.onSuccess {
                                            apiKey = ""; message = "Kredensial API katalog berhasil disimpan terenkripsi."; load()
                                        }.onFailure { error = it.message ?: "Kredensial gagal disimpan." }
                                        saving = false
                                    }
                                }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (saving) "Menyimpan..." else "Simpan Kredensial", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                        }
                    }
                }
                item {
                    Card {
                        Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("Sinkronisasi katalog", style = MaterialTheme.typography.titleMedium)
                            Text("Mengambil daftar harga Digiflazz dan memperbarui katalog produk, kategori, harga, serta status provider. Backend membatasi sinkronisasi seluruh katalog maksimal sekali per 5 menit.", color = Muted, fontSize = 10.sp)
                            Button(enabled = !syncing && data.configured, onClick = { confirmSync = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                                Text(if (syncing) "Sinkronisasi..." else "Sinkronkan Katalog Sekarang", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                item { Text("Riwayat sinkronisasi", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold) }
                if (logs.isEmpty()) item { Text("Belum ada riwayat sinkronisasi.", color = Muted, fontSize = 11.sp) }
                items(logs, key = { it.id }) { CatalogLogCard(it) }
            }
        }
        if (info == null && !loading && error == null) Text("Belum ada data katalog.", color = Muted)
    }

    if (confirmSync) AlertDialog(
        onDismissRequest = { if (!syncing) confirmSync = false },
        title = { Text("Sinkronkan katalog Production?") },
        text = { Text("Proses ini dapat mengubah harga modal, harga jual otomatis, kategori, dan status produk yang berasal dari provider. Produk manual dan riwayat transaksi tetap dipertahankan sesuai aturan backend.") },
        confirmButton = {
            Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !syncing, onClick = {
                scope.launch {
                    syncing = true; error = null
                    runCatching { repo.syncCatalog() }.onSuccess {
                        message = it; confirmSync = false; load()
                    }.onFailure { error = it.message ?: "Sinkronisasi katalog gagal." }
                    syncing = false
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text(if (syncing) "Memproses..." else "Ya, Sinkronkan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        },
        dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !syncing, onClick = { confirmSync = false }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
    )
}

@Composable
private fun CatalogLogCard(item: ProviderLog) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.status.uppercase(), Modifier.weight(1f), color = if (item.status == "success") TealDark else Ink, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                Text(item.createdAt, color = Muted, fontSize = 9.sp)
            }
            if (item.summary.isNotBlank()) Text(item.summary, color = Muted, fontSize = 10.sp, maxLines = 3)
        }
    }
}
