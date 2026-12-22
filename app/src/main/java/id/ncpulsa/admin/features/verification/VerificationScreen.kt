package id.ncpulsa.admin.features.verification

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.verification.AdminIdentityVerification
import id.ncpulsa.admin.data.verification.AdminVerificationRepository
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun VerificationScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val repository = remember(context) { AdminVerificationRepository(context) }
    val reloadSignal = LocalAdminReloadSignal.current
    val scope = rememberCoroutineScope()
    var records by remember { mutableStateOf<List<AdminIdentityVerification>>(emptyList()) }
    var status by remember { mutableStateOf("pending") }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var selectedRecord by remember { mutableStateOf<AdminIdentityVerification?>(null) }
    var selectedDecision by remember { mutableStateOf("") }
    var decisionNote by remember { mutableStateOf("") }
    var decisionLoading by remember { mutableStateOf(false) }
    var photoRecord by remember { mutableStateOf<AdminIdentityVerification?>(null) }
    var photoKind by remember { mutableStateOf("ktp") }
    var photoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var photoLoading by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    DisposableEffect(photoBitmap) {
        onDispose { photoBitmap?.takeUnless { it.isRecycled }?.recycle() }
    }
    val load: (String) -> Unit = { target ->
        scope.launch {
            loading = true
            error = null
            runCatching { repository.load(target) }
                .onSuccess { records = it }
                .onFailure { error = it.message ?: "Data verifikasi gagal dimuat." }
            loading = false
        }
    }
    LaunchedEffect(repository, reloadSignal) { load(status) }

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Verifikasi Identitas", fontSize = 21.sp, color = Ink, fontWeight = FontWeight.Bold)
                Text("Data pengajuan • data sensitif disamarkan • keputusan admin", fontSize = 11.sp, color = Muted)
            }
            if (loading) CircularProgressIndicator(Modifier.size(20.dp), color = Teal, strokeWidth = 2.dp)
            else TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { load(status) }) { Text("Muat ulang", color = TealDark, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("pending" to "Menunggu", "approved" to "Disetujui", "rejected" to "Ditolak", "all" to "Semua").forEach { item ->
                FilterChip(selected = status == item.first, onClick = {
                    if (status != item.first) { status = item.first; load(item.first) }
                }, label = { Text(item.second, fontSize = 10.sp) })
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF7F8)),
            shape = RoundedCornerShape(11.dp)) {
            Row(Modifier.padding(11.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("🔒", fontSize = 16.sp)
                Text("NIK lengkap dan dokumen identitas tidak ditampilkan di daftar ini.", color = Ink, fontSize = 10.sp)
            }
        }
        if (error != null) Text("Gagal memuat: " + error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        successMessage?.let { Text(it, color = TealDark, fontSize = 11.sp) }
        Text("Pengajuan ditemukan: " + records.size, color = Muted, fontSize = 11.sp)
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)) {
            if (!loading && records.isEmpty() && error == null) item {
                Text("Tidak ada pengajuan pada filter ini.", color = Muted, modifier = Modifier.padding(vertical = 18.dp))
            }
            items(records, key = { it.id }) { item ->
                VerificationCard(
                    item,
                    onDecision = { decision ->
                        selectedRecord = item
                        selectedDecision = decision
                        decisionNote = ""
                    },
                    onViewPhoto = { kind ->
                        photoRecord = item
                        photoKind = kind
                        photoBitmap = null
                        photoError = null
                        photoLoading = true
                        scope.launch {
                            runCatching { repository.loadPhoto(item.id, kind) }
                                .onSuccess { loaded ->
                                    if (photoRecord?.id == item.id && photoKind == kind) photoBitmap = loaded
                                    else loaded.recycle()
                                }
                                .onFailure { failure ->
                                    if (photoRecord?.id == item.id && photoKind == kind) {
                                        photoError = failure.message ?: "Foto identitas gagal dibuka."
                                    }
                                }
                            if (photoRecord?.id == item.id && photoKind == kind) photoLoading = false
                        }
                    }
                )
            }
        }
        if (photoRecord != null) {
            val record = photoRecord!!
            val photoTitle = if (photoKind == "ktp") "Foto KTP" else "Foto Selfie"
            AlertDialog(
                onDismissRequest = {
                    photoRecord = null
                    photoBitmap = null
                    photoError = null
                },
                title = { Text("$photoTitle • ${record.name.ifBlank { record.username }}") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        when {
                            photoLoading -> Box(
                                Modifier.fillMaxWidth().height(230.dp),
                                contentAlignment = Alignment.Center
                            ) { CircularProgressIndicator(color = Teal) }
                            photoError != null -> Text(photoError.orEmpty(), color = MaterialTheme.colorScheme.error)
                            photoBitmap != null -> Image(
                                bitmap = photoBitmap!!.asImageBitmap(),
                                contentDescription = photoTitle,
                                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                                contentScale = ContentScale.Fit
                            )
                            else -> Text("Foto belum tersedia.")
                        }
                        Text(
                            "Foto diambil melalui akses privat Google Drive dan tidak disimpan sebagai file publik.",
                            color = Muted,
                            fontSize = 10.sp
                        )
                    }
                },
                confirmButton = {
                    TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = {
                        photoRecord = null
                        photoBitmap = null
                        photoError = null
                    }) { Text("Tutup", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                }
            )
        }
        if (selectedRecord != null) {
            val record = selectedRecord!!
            val approving = selectedDecision == "approved"
            AlertDialog(
                onDismissRequest = { if (!decisionLoading) selectedRecord = null },
                title = { Text(if (approving) "Setujui verifikasi?" else "Tolak verifikasi?") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(record.name.ifBlank { record.username } + " • @" + record.username)
                        Text("NIK berakhir •••• " + record.nikLast4, color = Muted, fontSize = 11.sp)
                        Text(
                            if (approving) "Pastikan data dan dokumen telah diperiksa sebelum menyetujui."
                            else "Alasan penolakan wajib diisi agar member mengetahui perbaikan yang diperlukan.",
                            color = Muted, fontSize = 11.sp
                        )
                        OutlinedTextField(
                            value = decisionNote,
                            onValueChange = { if (it.length <= 500) decisionNote = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(if (approving) "Catatan admin (opsional)" else "Alasan penolakan (wajib)") },
                            minLines = 2, maxLines = 4
                        )
                    }
                },
                confirmButton = {
                    Button(modifier = Modifier.heightIn(min = 48.dp), 
                        enabled = !decisionLoading && (approving || decisionNote.trim().length >= 3),
                        onClick = {
                            scope.launch {
                                decisionLoading = true
                                runCatching { repository.decide(record.id, selectedDecision, decisionNote) }
                                    .onSuccess {
                                        successMessage = if (approving) "Verifikasi identitas berhasil disetujui."
                                            else "Verifikasi identitas berhasil ditolak."
                                        selectedRecord = null
                                        load(status)
                                    }
                                    .onFailure { error = it.message ?: "Keputusan verifikasi gagal disimpan." }
                                decisionLoading = false
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (approving) TealDark else MaterialTheme.colorScheme.error
                        )
                    ) { Text(if (decisionLoading) "Memproses..." else if (approving) "Ya, Setujui" else "Ya, Tolak", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                },
                dismissButton = {
                    TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled = !decisionLoading, onClick = { selectedRecord = null }) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                }
            )
        }
    }
}

@Composable
private fun VerificationCard(item: AdminIdentityVerification, onDecision: (String) -> Unit, onViewPhoto: (String) -> Unit) {
    val statusColor = when (item.status) {
        "approved" -> TealDark
        "rejected" -> MaterialTheme.colorScheme.error
        else -> Color(0xFF9A6A16)
    }
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), border = BorderStroke(1.dp, Line)) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.name.ifBlank { item.username }, Modifier.weight(1f), color = Ink,
                    fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(item.status.uppercase(), color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text("@${item.username} • ID ${item.userId}", color = Muted, fontSize = 10.sp)
            Text("NIK berakhir •••• ${item.nikLast4.ifBlank { "—" }}", color = Ink, fontSize = 11.sp)
            if (item.phone.isNotBlank()) Text("Telepon: ${item.phone}", color = Muted, fontSize = 10.sp)
            if (item.email.isNotBlank()) Text("Email: ${item.email}", color = Muted, fontSize = 10.sp)
            Text("OCR: ${item.ocrStatus.ifBlank { "Belum ada hasil" }}" +
                (item.ocrConfidence?.let { " • ${"%.0f".format(Locale.US, it * 100)}%" } ?: ""),
                color = Muted, fontSize = 10.sp)
            Text("Diajukan: ${formatIdentityDate(item.submittedAt)}", color = Muted, fontSize = 10.sp)
            if (item.reviewedAt.isNotBlank()) Text("Diperiksa: ${formatIdentityDate(item.reviewedAt)} • ${item.reviewer}",
                color = Muted, fontSize = 10.sp)
            if (item.reviewNote.isNotBlank()) Text("Catatan: ${item.reviewNote}", color = Muted, fontSize = 10.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onViewPhoto("ktp") },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("KTP", fontSize = 11.sp, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                OutlinedButton(
                    onClick = { onViewPhoto("selfie") },
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                ) { Text("Selfie", fontSize = 11.sp, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            }
            if (item.status == "pending") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onDecision("approved") },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealDark)
                    ) { Text("Setujui", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                    OutlinedButton(
                        onClick = { onDecision("rejected") },
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) { Text("Tolak", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
                }
            }
        }
    }
}

private fun formatIdentityDate(value: String): String = runCatching {
    DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm 'WIB'", Locale("id", "ID"))
        .withZone(ZoneId.of("Asia/Jakarta")).format(Instant.parse(value))
}.getOrDefault(value)
