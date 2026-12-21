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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.provider.AdminProviderRepository
import id.ncpulsa.admin.data.provider.DigiflazzProviderSnapshot
import id.ncpulsa.admin.data.provider.ProviderCheck
import id.ncpulsa.admin.data.provider.ProviderLog
import kotlinx.coroutines.launch

@Composable internal fun ProviderScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminProviderRepository(context) }
    val scope = rememberCoroutineScope()
    var snapshot by remember { mutableStateOf<DigiflazzProviderSnapshot?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    fun load() { scope.launch {
        loading = true; error = null
        runCatching { repo.digiflazzSnapshot() }.onSuccess { snapshot = it }
            .onFailure { error = it.message ?: "Status provider gagal dimuat." }
        loading = false
    } }
    LaunchedEffect(repo) { load() }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Provider Digiflazz", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Status koneksi dan webhook • hanya baca", color = Muted, fontSize = 10.sp)
            }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp)
            else TextButton(onClick = ::load) { Text("Periksa", color = TealDark) }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        snapshot?.let { data ->
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                item { ProviderOverview(data) }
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
                item { Text("Pemeriksaan status dapat menguji kesehatan relay. APK tidak mengaktifkan mode Production, mengubah kredensial, mengirim ping webhook, atau menjalankan transaksi.", color = Muted, fontSize = 10.sp) }
            }
        }
        if (snapshot == null && !loading && error == null) Text("Belum ada data provider.", color = Muted)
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
        Text(label, color = Muted, fontSize = 10.sp)
        Text(value, color = Ink, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}
@Composable private fun SectionTitle(value: String) { Text(value, color = Ink, fontSize = 14.sp, fontWeight = FontWeight.Bold) }

@Composable private fun ProviderLogRow(item: ProviderLog) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(item.reference.ifBlank { item.status.ifBlank { "Aktivitas provider" } }, color = Ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(listOfNotNull(item.httpStatus.takeIf { it > 0 }?.let { "HTTP $it" }, item.durationMs.takeIf { it > 0 }?.let { "$it ms" }, item.createdAt.takeIf { it.isNotBlank() }).joinToString(" • "), color = Muted, fontSize = 9.sp)
        }
    }
}
