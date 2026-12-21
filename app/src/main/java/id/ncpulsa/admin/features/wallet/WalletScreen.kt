package id.ncpulsa.admin.features.wallet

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
import id.ncpulsa.admin.data.wallet.AdminWalletAccount
import id.ncpulsa.admin.data.wallet.AdminWalletPage
import id.ncpulsa.admin.data.wallet.AdminWalletRepository
import id.ncpulsa.admin.ui.components.maskAdminEmail
import id.ncpulsa.admin.ui.components.maskAdminPhone
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun WalletScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminWalletRepository(context) }
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<AdminWalletPage?>(null) }
    var query by remember { mutableStateOf("") }
    var appliedQuery by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val load: (Int, String) -> Unit = { offset, term ->
        scope.launch {
            loading = true; error = null
            runCatching { repository.load(offset = offset, search = term) }
                .onSuccess { page = it; appliedQuery = term }
                .onFailure { error = it.message ?: "Wallet gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repository) { load(0, "") }
    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Wallet Anggota", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text("Saldo anggota dari server • hanya baca", color = Muted, fontSize = 11.sp)
            }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp)
            else TextButton(onClick = { load(page?.offset ?: 0, appliedQuery) }) { Text("Muat ulang", color = TealDark) }
        }
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(),
            singleLine = true, label = { Text("Cari anggota") }, placeholder = { Text("Nama, username, email, atau telepon") },
            shape = RoundedCornerShape(12.dp))
        Button(onClick = { load(0, query.trim()) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Cari Wallet")
        }
        if (error != null) Text("Gagal memuat: " + error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        page?.let { Text("Data: ${it.items.size} akun • halaman ${it.offset / it.limit + 1}", color = Muted, fontSize = 11.sp) }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!loading && page?.items.isNullOrEmpty() && error == null) item {
                Text("Tidak ada akun wallet ditemukan.", color = Muted, modifier = Modifier.padding(vertical = 20.dp))
            }
            items(page?.items.orEmpty(), key = { it.userId }) { WalletCard(it) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { load(((page?.offset ?: 0) - (page?.limit ?: 10)).coerceAtLeast(0), appliedQuery) },
                enabled = !loading && (page?.offset ?: 0) > 0) { Text("Sebelumnya") }
            Text("${page?.limit ?: 10} akun per halaman", color = Muted, fontSize = 10.sp)
            Button(onClick = { load((page?.offset ?: 0) + (page?.limit ?: 10), appliedQuery) },
                enabled = !loading && (page?.items?.size ?: 0) == (page?.limit ?: 10)) { Text("Berikutnya") }
        }
    }
}
@Composable
private fun WalletCard(item: AdminWalletAccount) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.name.ifBlank { item.username }, Modifier.weight(1f), color = Ink, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(item.level.uppercase(), color = TealDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text("@${item.username} • ${item.status}", color = Muted, fontSize = 10.sp)
            Text(formatWalletRupiah(item.balance), color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            if (item.email.isNotBlank()) Text(maskAdminEmail(item.email), color = Muted, fontSize = 10.sp)
            if (item.phone.isNotBlank()) Text(maskAdminPhone(item.phone), color = Muted, fontSize = 10.sp)
            Text("ID anggota: ${item.userId}", color = Muted, fontSize = 9.sp)
        }
    }
}
private fun formatWalletRupiah(value: Long) =
    "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(value)
