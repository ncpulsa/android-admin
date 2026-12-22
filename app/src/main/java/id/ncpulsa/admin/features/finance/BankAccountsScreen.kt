package id.ncpulsa.admin.features.finance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.finance.AdminBankAccount
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.data.finance.AdminFinanceRepository
import kotlinx.coroutines.launch

@Composable
internal fun BankAccountsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repo = remember(context) { AdminFinanceRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var rows by remember { mutableStateOf<List<AdminBankAccount>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var selected by remember { mutableStateOf<AdminBankAccount?>(null) }
    var editing by remember { mutableStateOf(false) }
    var dialogOpen by remember { mutableStateOf(false) }
    var bank by remember { mutableStateOf("") }
    var owner by remember { mutableStateOf("") }
    var number by remember { mutableStateOf("") }
    var active by remember { mutableStateOf(true) }

    fun load() {
        scope.launch {
            loading = true; error = null
            runCatching { repo.bankAccounts() }.onSuccess { rows = it }
                .onFailure { error = it.message ?: "Rekening bank gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repo, reloadSignal) { load() }

    Column(modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        
        Button(onClick = { editing = false; selected = null; bank = ""; owner = ""; number = ""; active = true; dialogOpen = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Tambah Rekening", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        message?.let { Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 11.sp) }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            item { FinanceInfoCard("Ringkasan", listOf("Total rekening" to rows.size.toString(), "Aktif" to rows.count { it.active }.toString(), "Nonaktif" to rows.count { !it.active }.toString()), "Perubahan tersimpan langsung melalui API dan dapat dimuat ulang.") }
            items(rows, key = { it.id }) { r ->
                Card {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(r.bankName, style = MaterialTheme.typography.titleMedium)
                        Text(r.accountName + " • " + r.accountNumber, style = MaterialTheme.typography.bodyMedium)
                        Text(if (r.active) "Aktif" else "Nonaktif", style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = { editing = true; selected = r; bank = r.bankName; owner = r.accountName; number = r.accountNumber; active = r.active; dialogOpen = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Ubah Rekening", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                    }
                }
            }
            if (rows.isEmpty() && !loading && error == null) item { Text("Belum ada rekening bank.", fontSize = 11.sp) }
        }
    }

    if (dialogOpen) {
        AlertDialog(
            onDismissRequest = { dialogOpen = false; selected = null },
            title = { Text(if (selected == null) "Tambah rekening" else "Ubah rekening") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(bank, { bank = it }, label = { Text("Nama bank") }, singleLine = true)
                    OutlinedTextField(owner, { owner = it }, label = { Text("Nama pemilik") }, singleLine = true)
                    OutlinedTextField(number, { number = it }, label = { Text("Nomor rekening") }, singleLine = true)
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(active, { active = it }); Text("Rekening aktif")
                    }
                }
            },
            confirmButton = {
                Button(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving && bank.trim().length >= 2 && owner.trim().length >= 2 && number.filterNot { it.isWhitespace() || it == '-' }.matches(Regex("\\d{5,30}")),
                    onClick = {
                        scope.launch {
                            saving = true
                            runCatching {
                                val target = selected
                                if (target == null) repo.createBankAccount(bank, owner, number, active)
                                else repo.updateBankAccount(target.id, bank, owner, number, active)
                            }.onSuccess {
                                message = "Rekening berhasil disimpan."; dialogOpen = false; selected = null; load()
                            }.onFailure { error = it.message ?: "Rekening gagal disimpan." }
                            saving = false
                        }
                    }) { Text(if (saving) "Menyimpan..." else "Simpan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            },
            dismissButton = { TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !saving, onClick = { dialogOpen = false; selected = null }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } }
        )
    }
}
