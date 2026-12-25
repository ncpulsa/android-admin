package id.ncpulsa.admin.features.administration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.administration.AdminAdministrationRepository
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.data.administration.ManagedAdmin
import id.ncpulsa.admin.data.administration.AdminRole
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AdminManagementScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminAdministrationRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var admins by remember { mutableStateOf<List<ManagedAdmin>>(emptyList()) }
    var roles by remember { mutableStateOf<List<AdminRole>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var isSuperAdmin by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<ManagedAdmin?>(null) }
    var creating by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var roleId by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("active") }
    var roleMenuExpanded by remember { mutableStateOf(false) }

    fun load() {
        scope.launch {
            loading = true
            error = null
            runCatching { repo.admins() }
                .onSuccess { admins = it.first; roles = it.second; if (roleId.isBlank()) roleId = it.second.firstOrNull()?.id.orEmpty() }
                .onFailure { error = it.message ?: "Daftar admin gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) {
        runCatching { repo.currentAdminRole() }
            .onSuccess { isSuperAdmin = it == "Super Admin" }
            .onFailure {
                admins = emptyList()
                roles = emptyList()
                error = it.message ?: "Peran admin gagal diverifikasi."
            }
    }
    LaunchedEffect(repo, reloadSignal, isSuperAdmin) {
        if (isSuperAdmin) load() else {
            admins = emptyList()
            roles = emptyList()
        }
    }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        
        if (isSuperAdmin) Button(onClick = {
            creating = true; selected = null; username = ""; displayName = ""; email = ""; password = ""; roleId = roles.firstOrNull()?.id.orEmpty(); status = "active"
        }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Tambah Admin", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            item {
                AdministrationCard("Ringkasan", listOf(
                    "Total akun admin" to admins.size.toString(),
                    "Role tersedia" to roles.size.toString(),
                    "Admin aktif" to admins.count { it.status == "active" }.toString()
                ), "Aksi perubahan hanya tersedia untuk Super Admin. Backend mencegah perubahan pada akun sendiri dan melindungi satu-satunya Super Admin aktif.")
            }
            items(admins, key = { it.id }) { a ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(a.displayName.ifBlank { a.username }, style = MaterialTheme.typography.titleMedium)
                        Text("@" + a.username + " • " + a.roleName, style = MaterialTheme.typography.bodySmall)
                        Text("Email: " + a.email + " • Status: " + a.status, style = MaterialTheme.typography.bodySmall)
                        Text("Login terakhir: " + a.lastLoginAt, style = MaterialTheme.typography.bodySmall)
                        if (isSuperAdmin) OutlinedButton(onClick = {
                            selected = a; creating = false; username = a.username; displayName = a.displayName
                            email = a.email; password = ""; roleId = a.roleId; status = a.status
                        }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Ubah Role / Status", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                    }
                }
            }
            if (admins.isEmpty() && !loading && error == null) item { Text("Belum ada data admin.", fontSize = 11.sp) }
        }
    }

    if (creating || selected != null) {
        val isCreate = creating
        AlertDialog(
            onDismissRequest = { if (!saving) { creating = false; selected = null } },
            title = { Text(if (isCreate) "Buat akun admin" else "Ubah admin") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isCreate) {
                        OutlinedTextField(username, { username = it }, label = { Text("Username") }, singleLine = true)
                        OutlinedTextField(displayName, { displayName = it }, label = { Text("Nama tampilan") }, singleLine = true)
                        OutlinedTextField(email, { email = it }, label = { Text("Email (opsional)") }, singleLine = true)
                        OutlinedTextField(password, { password = it }, label = { Text("Password (minimal 12 karakter)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
                    } else {
                        Text("@" + (selected?.username ?: "") + " • " + (selected?.displayName ?: ""))
                        Text("Perubahan akun sendiri tidak diizinkan. Gunakan admin Super Admin lain.", style = MaterialTheme.typography.bodySmall)
                    }
                    Text("Role", style = MaterialTheme.typography.labelMedium)
                    val selectedRole = roles.firstOrNull { it.id == roleId }
                    ExposedDropdownMenuBox(
                        expanded = roleMenuExpanded,
                        onExpandedChange = { roleMenuExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedRole?.name ?: "Pilih role admin",
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleMenuExpanded)
                            },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors()
                        )
                        ExposedDropdownMenu(
                            expanded = roleMenuExpanded,
                            onDismissRequest = { roleMenuExpanded = false }
                        ) {
                            roles.forEach { role ->
                                DropdownMenuItem(
                                    text = {
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(role.name)
                                            if (role.description.isNotBlank()) {
                                                Text(role.description, style = MaterialTheme.typography.bodySmall)
                                            }
                                        }
                                    },
                                    onClick = {
                                        roleId = role.id
                                        roleMenuExpanded = false
                                    },
                                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                                )
                            }
                        }
                    }
                    if (!isCreate) {
                        Text("Status", style = MaterialTheme.typography.labelMedium)
                        listOf("active", "inactive", "blocked").forEach { value ->
                            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                                RadioButton(selected = status == value, onClick = { status = value })
                                Text(value)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving && roleId.isNotBlank() && (!isCreate || (username.length >= 3 && displayName.length >= 2 && password.length >= 12)),
                    onClick = {
                        scope.launch {
                            saving = true
                            runCatching {
                                if (isCreate) repo.createAdmin(username, displayName, email, password, roleId)
                                else repo.updateAdmin(selected!!.id, roleId, status)
                            }.onSuccess {
                                message = if (isCreate) "Akun admin berhasil dibuat." else "Role/status admin berhasil diperbarui."
                                creating = false; selected = null; load()
                            }.onFailure { error = it.message ?: "Perubahan admin gagal disimpan." }
                            saving = false
                        }
                    }) { Text(if (saving) "Menyimpan..." else if (isCreate) "Buat Admin" else "Simpan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            },
            dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = { creating = false; selected = null }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
        )
    }
}
