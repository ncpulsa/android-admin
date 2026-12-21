package id.ncpulsa.admin.features.users

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.users.AdminUserData
import id.ncpulsa.admin.data.users.AdminUsersPage
import id.ncpulsa.admin.data.users.AdminUsersRepository
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
internal fun UsersScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminUsersRepository(context) }
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<AdminUsersPage?>(null) }
    var query by remember { mutableStateOf("") }
    var offset by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val load: (Int) -> Unit = { targetOffset ->
        scope.launch {
            loading = true
            error = null
            runCatching { repository.loadPage(offset = targetOffset) }
                .onSuccess { page = it; offset = it.offset }
                .onFailure { error = it.message ?: "Daftar pengguna gagal dimuat." }
            loading = false
        }
    }

    LaunchedEffect(repository) { load(0) }

    val term = query.trim().lowercase(Locale("id", "ID"))
    val visibleUsers = page?.items.orEmpty().filter { user ->
        term.isBlank() || listOf(user.username, user.name, user.email, user.phone)
            .any { it.lowercase(Locale("id", "ID")).contains(term) }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Manajemen Pengguna", fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("Daftar akun dari server NcPulsa", fontSize = 12.sp, color = Muted)
            }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Teal)
            else TextButton(onClick = { load(offset) }) { Text("Muat ulang", color = TealDark) }
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Cari di halaman ini") },
            placeholder = { Text("Nama, username, email, atau HP") },
            shape = RoundedCornerShape(12.dp)
        )

        if (error != null) Text("Gagal memuat pengguna: $error", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)

        if (page != null) {
            Text(
                "Menampilkan ${page!!.items.size} akun • Halaman ${offset / page!!.limit.coerceAtLeast(1) + 1}",
                color = Muted, fontSize = 11.sp
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            if (page != null && visibleUsers.isEmpty()) {
                item {
                    Text(
                        if (page!!.items.isEmpty()) "Belum ada data pengguna." else "Tidak ada hasil pada halaman ini.",
                        color = Muted, modifier = Modifier.padding(vertical = 18.dp)
                    )
                }
            }
            items(visibleUsers, key = { it.id }) { user -> UserCard(user) }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { load((offset - (page?.limit ?: 50)).coerceAtLeast(0)) },
                enabled = !loading && offset > 0
            ) { Text("Sebelumnya") }
            Text("50 akun per halaman", fontSize = 10.sp, color = Muted)
            Button(
                onClick = { load(offset + (page?.limit ?: 50)) },
                enabled = !loading && page != null && page!!.items.size == page!!.limit
            ) { Text("Berikutnya") }
        }
    }
}

@Composable
private fun UserCard(user: AdminUserData) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(containerColor = androidx.compose.ui.graphics.Color.White),
        border = BorderStroke(1.dp, Line)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    user.name.ifBlank { user.username },
                    modifier = Modifier.weight(1f),
                    color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp
                )
                val statusColor = if (user.status.equals("active", true)) TealDark else Muted
                Text(user.status.ifBlank { "—" }, color = statusColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
            Text("@${user.username}", color = Muted, fontSize = 11.sp)
            if (user.email.isNotBlank()) Text(user.email, color = Ink, fontSize = 12.sp)
            if (user.phone.isNotBlank()) Text(user.phone, color = Muted, fontSize = 11.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Level: ${user.level.ifBlank { "—" }}", color = Muted, fontSize = 10.sp)
                Spacer(Modifier.weight(1f))
                Text("Saldo ${formatRupiah(user.balance)}", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
            if (user.isDemo) Text("AKUN DEMO", color = TealDark, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private fun formatRupiah(value: Long): String =
    "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(value)
