package id.ncpulsa.admin.features.communication

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.data.communication.AdminCommunicationRepository
import id.ncpulsa.admin.data.communication.WhatsAppOtpProvider
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WhatsAppOtpScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminCommunicationRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var providers by remember { mutableStateOf<List<WhatsAppOtpProvider>>(emptyList()) }
    var isSuperAdmin by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var dialog by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<WhatsAppOtpProvider?>(null) }
    var providerType by remember { mutableStateOf("fonnte") }
    var name by remember { mutableStateOf("") }
    var endpoint by remember { mutableStateOf("https://api.fonnte.com/send") }
    var method by remember { mutableStateOf("POST") }
    var providerTypeMenu by remember { mutableStateOf(false) }
    var methodMenu by remember { mutableStateOf(false) }
    var token by remember { mutableStateOf("") }
    var enabled by remember { mutableStateOf(true) }
    var priority by remember { mutableStateOf("100") }
    var authHeader by remember { mutableStateOf("Authorization") }
    var authPrefix by remember { mutableStateOf("") }
    var contentType by remember { mutableStateOf("application/json") }
    var bodyTemplate by remember { mutableStateOf("{\"phone\":\"{{phone}}\",\"message\":\"{{message}}\"}") }
    var queryTemplate by remember { mutableStateOf("phone={{phone}}&message={{message}}") }
    var testPhone by remember { mutableStateOf("") }
    var testing by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<WhatsAppOtpProvider?>(null) }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repo.otpProviders() }.onSuccess { providers = it }
                .onFailure { error = it.message ?: "Pengaturan OTP gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo) {
        runCatching { repo.currentAdminRole() }.onSuccess { isSuperAdmin = it == "Super Admin" }
    }
    LaunchedEffect(repo, reloadSignal) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
        
        if (isSuperAdmin) Button(onClick = {
            selected = null; providerType = "fonnte"; name = "Fonnte"; endpoint = "https://api.fonnte.com/send"
            method = "POST"; token = ""; enabled = true; priority = "100"; authHeader = "Authorization"; authPrefix = ""; contentType = "application/json"; bodyTemplate = "{\"phone\":\"{{phone}}\",\"message\":\"{{message}}\"}"; queryTemplate = "phone={{phone}}&message={{message}}"; dialog = true
        }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Tambah Provider", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        OutlinedTextField(testPhone, { testPhone = it.filter(Char::isDigit).take(15) },
            modifier = Modifier.fillMaxWidth(), label = { Text("Nomor WhatsApp untuk tes (628...)") }, singleLine = true)
        OutlinedButton(enabled = isSuperAdmin && !testing && testPhone.matches(Regex("628[1-9][0-9]{7,10}")),
            onClick = {
                scope.launch {
                    testing = true; error = null
                    runCatching { repo.testOtpProvider(testPhone) }.onSuccess { message = it }
                        .onFailure { error = it.message ?: "Tes provider gagal." }
                    testing = false
                }
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text(if (testing) "Mengirim tes..." else "Tes Failover Provider", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            item {
                CommunicationInfoCard("Ringkasan", listOf(
                    "Jumlah provider" to providers.size.toString(),
                    "Provider aktif" to providers.count { it.enabled }.toString(),
                    "Strategi" to "Prioritas terendah lebih dahulu"
                ), "Token dan API key tidak pernah ditampilkan. Kredensial disimpan terenkripsi oleh backend.")
            }
            if (providers.isEmpty() && !loading && error == null) item { Text("Belum ada provider OTP yang terdaftar.", color = Muted, fontSize = 11.sp) }
            items(providers, key = { it.id }) { provider ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(provider.name, style = MaterialTheme.typography.titleMedium)
                        Text(provider.type + " • " + if (provider.enabled) "Aktif" else "Nonaktif", style = MaterialTheme.typography.bodySmall)
                        Text("Prioritas: " + provider.priority + " • Metode: " + provider.method, style = MaterialTheme.typography.bodySmall)
                        Text("Token: " + if (provider.tokenSaved) "Tersimpan (rahasia)" else "Belum tersimpan", style = MaterialTheme.typography.bodySmall)
                        Text("Endpoint: " + provider.endpoint, style = MaterialTheme.typography.bodySmall)
                        if (isSuperAdmin) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                selected = provider; providerType = provider.type; name = provider.name
                                endpoint = provider.endpoint; method = provider.method; token = ""
                                enabled = provider.enabled; priority = provider.priority.toString(); authHeader = provider.authHeader; authPrefix = provider.authPrefix; contentType = provider.contentType; bodyTemplate = provider.bodyTemplate; queryTemplate = provider.queryTemplate; dialog = true
                            }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Ubah", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                            TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { deleteTarget = provider }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Hapus", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                        }
                    }
                }
            }
        }
    }

    if (dialog) AlertDialog(
        onDismissRequest = { if (!saving) dialog = false },
        title = { Text(if (selected == null) "Tambah Provider OTP" else "Ubah Provider OTP") },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (selected == null) {
                    ExposedDropdownMenuBox(
                        expanded = providerTypeMenu,
                        onExpandedChange = { providerTypeMenu = it }
                    ) {
                        OutlinedTextField(
                            value = if (providerType == "fonnte") "Fonnte" else "Generic HTTP",
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            label = { Text("Jenis provider") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = providerTypeMenu) }
                        )
                        ExposedDropdownMenu(
                            expanded = providerTypeMenu,
                            onDismissRequest = { providerTypeMenu = false }
                        ) {
                            DropdownMenuItem(text = { Text("Fonnte") }, onClick = {
                                providerType = "fonnte"; name = "Fonnte"
                                endpoint = "https://api.fonnte.com/send"; method = "POST"
                                providerTypeMenu = false
                            })
                            DropdownMenuItem(text = { Text("Generic HTTP") }, onClick = {
                                providerType = "generic_http"; name = "Provider HTTP"
                                endpoint = ""; method = "POST"; providerTypeMenu = false
                            })
                        }
                    }
                }
                OutlinedTextField(name, { name = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Nama provider") }, singleLine = true)
                if (providerType == "generic_http") {
                    OutlinedTextField(endpoint, { endpoint = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Endpoint HTTPS (host harus diizinkan backend)") }, singleLine = true)
                    ExposedDropdownMenuBox(
                        expanded = methodMenu,
                        onExpandedChange = { methodMenu = it }
                    ) {
                        OutlinedTextField(
                            value = method,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            label = { Text("Metode HTTP") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = methodMenu) }
                        )
                        ExposedDropdownMenu(
                            expanded = methodMenu,
                            onDismissRequest = { methodMenu = false }
                        ) {
                            DropdownMenuItem(text = { Text("POST") }, onClick = { method = "POST"; methodMenu = false })
                            DropdownMenuItem(text = { Text("GET") }, onClick = { method = "GET"; methodMenu = false })
                        }
                    }
                    OutlinedTextField(authHeader, { authHeader = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Nama header autentikasi") }, singleLine = true)
                    OutlinedTextField(authPrefix, { authPrefix = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Prefix autentikasi (opsional)") }, singleLine = true)
                    OutlinedTextField(contentType, { contentType = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Content-Type") }, singleLine = true)
                    if (method == "POST") OutlinedTextField(bodyTemplate, { bodyTemplate = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Body template") }, minLines = 3, maxLines = 5)
                    if (method == "GET") OutlinedTextField(queryTemplate, { queryTemplate = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Query template (tanpa token)") }, minLines = 2, maxLines = 3)
                    Text("Placeholder: {{phone}}, {{otp}}, {{message}}. Token/API key dikirim melalui header autentikasi, bukan URL.", color = Muted, fontSize = 10.sp)
                } else Text("Fonnte memakai endpoint resmi dan metode POST.", color = Muted, fontSize = 11.sp)
                OutlinedTextField(token, { token = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text(if (selected == null) "Token / API key" else "Token baru (kosong = tidak berubah)") },
                    visualTransformation = PasswordVisualTransformation(), singleLine = true)
                OutlinedTextField(priority, { priority = it.filter(Char::isDigit).take(3) },
                    modifier = Modifier.fillMaxWidth(), label = { Text("Prioritas (1–999)") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(enabled, { enabled = it }); Text("Provider aktif")
                }
            }
        },
        confirmButton = {
            val priorityValue = priority.toIntOrNull()
            Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving && name.isNotBlank() && priorityValue != null && priorityValue in 1..999 &&
                (if (selected == null) token.isNotBlank() else token.isBlank() || token.length >= 10) &&
                (providerType == "fonnte" || (endpoint.startsWith("https://") && method in setOf("GET", "POST"))),
                onClick = {
                    scope.launch {
                        saving = true; error = null
                        runCatching {
                            val p = priorityValue!!
                            val item = selected
                            if (item == null) repo.addOtpProvider(name, providerType, endpoint, method, token, enabled, p, authHeader, authPrefix, contentType, bodyTemplate, queryTemplate)
                            else repo.updateOtpProvider(item.id, name, endpoint, method, token, enabled, p, authHeader, authPrefix, contentType, bodyTemplate, queryTemplate)
                        }.onSuccess {
                            message = "Pengaturan provider berhasil disimpan."; dialog = false; load()
                        }.onFailure { error = it.message ?: "Provider gagal disimpan." }
                        saving = false
                    }
                }) { Text(if (saving) "Menyimpan..." else "Simpan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        },
        dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = { dialog = false }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
    )

    deleteTarget?.let { provider ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus provider OTP?") },
            text = { Text("Provider " + provider.name + " akan dihapus dari daftar failover. Pastikan provider lain siap digunakan.") },
            confirmButton = {
                Button(modifier = Modifier.heightIn(min = 48.dp), onClick = {
                    scope.launch {
                        runCatching { repo.deleteOtpProvider(provider.id) }.onSuccess {
                            message = "Provider berhasil dihapus."; deleteTarget = null; load()
                        }.onFailure { error = it.message ?: "Provider gagal dihapus." }
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("Hapus", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            },
            dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { deleteTarget = null }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
        )
    }
}
