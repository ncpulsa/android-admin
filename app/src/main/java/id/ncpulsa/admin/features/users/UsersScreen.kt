package id.ncpulsa.admin.features.users

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.LocalAdminReloadSignal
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun UsersScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminUsersRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var page by remember { mutableStateOf<AdminUsersPage?>(null) }
    var query by remember { mutableStateOf("") }
    var offset by remember { mutableIntStateOf(0) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var selectedUser by remember { mutableStateOf<AdminUserData?>(null) }
    var action by remember { mutableStateOf("") }
    var editName by remember { mutableStateOf("") }
    var editEmail by remember { mutableStateOf("") }
    var editPhone by remember { mutableStateOf("") }
    var editLevel by remember { mutableStateOf("user") }
    var editStatus by remember { mutableStateOf("active") }
    var statusMenuExpanded by remember { mutableStateOf(false) }
    var roleMenuExpanded by remember { mutableStateOf(false) }
    var newPassword by remember { mutableStateOf("") }
    var actionLoading by remember { mutableStateOf(false) }
    var isSuperAdmin by remember { mutableStateOf(false) }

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

    LaunchedEffect(repository) {
        runCatching { repository.currentAdminRole() }
            .onSuccess { isSuperAdmin = it == "Super Admin" }
            .onFailure { error = it.message ?: "Peran admin gagal diverifikasi." }
    }
    LaunchedEffect(repository, reloadSignal) { load(offset) }

    val term = query.trim().lowercase(Locale("id", "ID"))
    val visibleUsers = page?.items.orEmpty().filter { user ->
        term.isBlank() || listOf(user.username, user.name, user.email, user.phone)
            .any { it.lowercase(Locale("id", "ID")).contains(term) }
    }

    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Cari di halaman ini") },
            placeholder = { Text("Nama, username, email, atau HP") },
            shape = RoundedCornerShape(12.dp)
        )

        message?.let { Text(it, color = TealDark, fontSize = 11.sp) }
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
            items(visibleUsers, key = { it.id }) { user ->
                UserCard(user, isSuperAdmin) { selectedAction ->
                    selectedUser = user
                    action = selectedAction
                    editName = user.name
                    editEmail = user.email
                    editPhone = user.phone
                    editLevel = user.level.ifBlank { "user" }.lowercase(Locale.ROOT)
                    roleMenuExpanded = false
                    statusMenuExpanded = false
                    editStatus = user.status.ifBlank { "active" }
                    newPassword = ""
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(modifier = Modifier.heightIn(min = 48.dp), 
                onClick = { load((offset - (page?.limit ?: 10)).coerceAtLeast(0)) },
                enabled = !loading && offset > 0
            ) { Text("<", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            Text("${page?.limit ?: 10} akun per halaman", fontSize = 10.sp, color = Muted)
            Button(modifier = Modifier.heightIn(min = 48.dp), 
                onClick = { load(offset + (page?.limit ?: 10)) },
                enabled = !loading && page != null && page!!.items.size == page!!.limit
            ) { Text(">", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
        }
    }

    val target = selectedUser
    if (target != null) {
        val title = when (action) {
            "edit" -> "Edit data member"
            "password" -> "Reset password member"
            "unlock_pin" -> "Buka kunci PIN transaksi"
            "reset_pin" -> "Reset PIN transaksi"
            "delete" -> "Hapus akun member permanen?"
            else -> "Kelola member"
        }
        AlertDialog(
            onDismissRequest = { if (!actionLoading) selectedUser = null },
            title = { Text(title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("@${target.username} • ID ${target.id}", color = Muted, fontSize = 11.sp)
                    when (action) {
                        "edit" -> {
                            OutlinedTextField(editName, { editName = it }, label = { Text("Nama") }, singleLine = true)
                            OutlinedTextField(editEmail, { editEmail = it }, label = { Text("Email") }, singleLine = true)
                            OutlinedTextField(editPhone, { editPhone = it }, label = { Text("Nomor HP") }, singleLine = true)
                            ExposedDropdownMenuBox(
                                expanded = roleMenuExpanded,
                                onExpandedChange = { roleMenuExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = when (editLevel) {
                                        "reseller" -> "Reseller"
                                        "agen" -> "Agen"
                                        else -> "User"
                                    },
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Role member") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleMenuExpanded)
                                    },
                                    modifier = Modifier.fillMaxWidth().menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = roleMenuExpanded,
                                    onDismissRequest = { roleMenuExpanded = false }
                                ) {
                                    listOf(
                                        "user" to "User",
                                        "reseller" to "Reseller",
                                        "agen" to "Agen"
                                    ).forEach { (value, label) ->
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = {
                                                editLevel = value
                                                roleMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            ExposedDropdownMenuBox(
                                expanded = statusMenuExpanded,
                                onExpandedChange = { statusMenuExpanded = it }
                            ) {
                                OutlinedTextField(
                                    value = when (editStatus) {
                                        "active" -> "Aktif"
                                        "inactive" -> "Nonaktif"
                                        "blocked" -> "Diblokir"
                                        else -> editStatus
                                    },
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Status member") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = statusMenuExpanded)
                                    },
                                    modifier = Modifier.fillMaxWidth().menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = statusMenuExpanded,
                                    onDismissRequest = { statusMenuExpanded = false }
                                ) {
                                    listOf(
                                        "active" to "Aktif",
                                        "inactive" to "Nonaktif",
                                        "blocked" to "Diblokir"
                                    ).forEach { (value, label) ->
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = {
                                                editStatus = value
                                                statusMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        "password" -> OutlinedTextField(
                            newPassword, { newPassword = it }, label = { Text("Password baru (8–128 karakter)") },
                            visualTransformation = PasswordVisualTransformation(), singleLine = true
                        )
                        "unlock_pin" -> Text("Membuka kunci PIN transaksi akan menghapus penghitung percobaan gagal dan masa blokir. Hanya Super Admin yang diizinkan.", color = Muted, fontSize = 12.sp)
                        "reset_pin" -> Text("PIN transaksi dan akses biometrik member akan direset. Member harus mengatur PIN baru melalui OTP email. Hanya Super Admin yang diizinkan.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                        "delete" -> Text("Akun hanya dapat dihapus jika saldo wallet tepat Rp0 dan tidak memiliki riwayat transaksi, deposit, pembayaran, mutasi saldo, komisi, penarikan, inquiry pascabayar, atau penggunaan promo. Dokumen identitas di Google Drive juga akan dihapus. Akun demo dilindungi. Tindakan ini permanen.", color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !actionLoading && when (action) {
                        "edit" -> editName.isNotBlank() && editLevel in setOf("user", "reseller", "agen") && editStatus in setOf("active", "inactive", "blocked")
                        "password" -> newPassword.length in 8..128
                        else -> true
                    },
                    onClick = {
                        scope.launch {
                            actionLoading = true
                            runCatching {
                                when (action) {
                                    "edit" -> repository.updateUser(target, editName, editEmail, editPhone, editLevel, editStatus)
                                    "password" -> repository.resetPassword(target.id, newPassword)
                                    "unlock_pin" -> repository.unlockTransactionPin(target.id)
                                    "reset_pin" -> repository.resetTransactionPin(target.id)
                                    "delete" -> repository.permanentlyDeleteMember(target.id)
                                    else -> Unit
                                }
                            }.onSuccess {
                                message = when (action) {
                                    "edit" -> "Data member berhasil diperbarui."
                                    "password" -> "Password member berhasil direset."
                                    "unlock_pin" -> "Kunci PIN transaksi berhasil dibuka."
                                    "reset_pin" -> "PIN transaksi dan biometrik berhasil direset."
                                    "delete" -> "Akun member berhasil dihapus permanen."
                                    else -> "Tindakan berhasil."
                                }
                                selectedUser = null
                                load(offset)
                            }.onFailure {
                                error = it.message ?: "Tindakan member gagal."
                            }
                            actionLoading = false
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (action == "delete") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
                ) { Text(if (actionLoading) "Memproses..." else if (action == "delete") "Hapus Permanen" else "Simpan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            },
            dismissButton = {
                TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !actionLoading, onClick = { selectedUser = null }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            }
        )
    }
}

@Composable
private fun UserCard(user: AdminUserData, isSuperAdmin: Boolean, onAction: (String) -> Unit) {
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
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { onAction("edit") }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Edit", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                OutlinedButton(onClick = { onAction("password") }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Reset sandi", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            }
            if (isSuperAdmin) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(onClick = { onAction("unlock_pin") }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Buka PIN", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                    OutlinedButton(onClick = { onAction("reset_pin") }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Reset PIN", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                }
                if (!user.isDemo && user.balance == 0L) OutlinedButton(onClick = { onAction("delete") }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Hapus Akun Permanen", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            }
        }
    }
}

private fun formatRupiah(value: Long): String =
    "Rp " + NumberFormat.getIntegerInstance(Locale("id", "ID")).format(value)
