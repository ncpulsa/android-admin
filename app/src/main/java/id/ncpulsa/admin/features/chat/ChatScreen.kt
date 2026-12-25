package id.ncpulsa.admin.features.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.PageBg
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.chat.AdminChatMessage
import id.ncpulsa.admin.data.chat.AdminChatRepository
import id.ncpulsa.admin.data.chat.AdminChatTicket
import id.ncpulsa.admin.ui.components.maskAdminPhone
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ChatCanvas = Color(0xFFF1F5F3)
private val IncomingBubble = Color.White
private val OutgoingBubble = Color(0xFFDDF5E8)

@Composable
internal fun ChatScreen(modifier: Modifier = Modifier, onBackToDashboard: () -> Unit = {}) {
    val context = LocalContext.current
    val repository = remember(context) { AdminChatRepository(context) }
    val scope = rememberCoroutineScope()
    var tickets by remember { mutableStateOf<List<AdminChatTicket>>(emptyList()) }
    var selected by remember { mutableStateOf<AdminChatTicket?>(null) }
    var messages by remember { mutableStateOf<List<AdminChatMessage>>(emptyList()) }
    var filter by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var draft by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showContactDetails by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var showCloseConfirmation by remember { mutableStateOf(false) }
    var isSuperAdmin by remember { mutableStateOf(false) }
    var chatActionLoading by remember { mutableStateOf(false) }

    fun refreshTickets() {
        scope.launch {
            loading = true
            error = null
            runCatching { repository.loadTickets(filter) }
                .onSuccess { tickets = it }
                .onFailure { error = it.message ?: "Daftar chat gagal dimuat." }
            loading = false
        }
    }
    fun openTicket(ticket: AdminChatTicket) {
        selected = ticket
        messages = emptyList()
        error = null
        scope.launch {
            loading = true
            runCatching { repository.loadMessages(ticket.id) }
                .onSuccess { messages = it }
                .onFailure { error = it.message ?: "Riwayat pesan gagal dimuat." }
            loading = false
        }
    }
    fun sendMessage() {
        val ticket = selected ?: return
        val text = draft.trim()
        if (text.isEmpty() || sending || ticket.status in listOf("resolved", "closed")) return
        scope.launch {
            sending = true
            error = null
            runCatching { repository.sendReply(ticket.id, text) }
                .onSuccess {
                    draft = ""
                    // The Worker moves a replied-to new ticket into processing.
                    selected = ticket.copy(status = "processing")
                    runCatching { repository.loadMessages(ticket.id) }
                        .onSuccess { messages = it }
                        .onFailure { error = it.message ?: "Pesan terkirim, tetapi riwayat belum diperbarui." }
                    refreshTickets()
                }
                .onFailure { error = it.message ?: "Pesan gagal dikirim." }
            sending = false
        }
    }

    fun markSelectedProcessing() {
        val ticket = selected ?: return
        if (ticket.status != "new" || chatActionLoading) return
        scope.launch {
            chatActionLoading = true
            runCatching { repository.markProcessing(ticket.id) }
                .onSuccess {
                    selected = ticket.copy(status = "processing")
                    refreshTickets()
                }
                .onFailure { error = it.message ?: "Status percakapan gagal diubah menjadi Diproses." }
            chatActionLoading = false
        }
    }

    fun closeSelectedTicket() {
        val ticket = selected ?: return
        if (ticket.status != "resolved" || chatActionLoading) return
        scope.launch {
            chatActionLoading = true
            runCatching { repository.closeTicket(ticket.id) }
                .onSuccess {
                    showCloseConfirmation = false
                    selected = ticket.copy(status = "closed")
                    refreshTickets()
                }
                .onFailure { error = it.message ?: "Percakapan gagal ditutup." }
            chatActionLoading = false
        }
    }

    fun resolveSelectedTicket() {
        val ticket = selected ?: return
        if (ticket.status != "processing" || chatActionLoading) return
        scope.launch {
            chatActionLoading = true
            runCatching { repository.resolveTicket(ticket.id) }
                .onSuccess {
                    selected = ticket.copy(status = "resolved")
                    refreshTickets()
                }
                .onFailure { error = it.message ?: "Percakapan gagal diselesaikan." }
            chatActionLoading = false
        }
    }
    fun deleteSelectedTicket() {
        val ticket = selected ?: return
        if (ticket.status != "closed" || chatActionLoading) return
        scope.launch {
            chatActionLoading = true
            runCatching { repository.permanentlyDeleteTicket(ticket.id) }
                .onSuccess {
                    showDeleteConfirmation = false
                    selected = null
                    messages = emptyList()
                    refreshTickets()
                }
                .onFailure { error = it.message ?: "Percakapan gagal dihapus." }
            chatActionLoading = false
        }
    }

    LaunchedEffect(repository) {
        runCatching { repository.currentAdminRole() }
            .onSuccess { isSuperAdmin = it == "Super Admin" }
            .onFailure { error = it.message ?: "Peran admin gagal diverifikasi." }
    }
    LaunchedEffect(filter) { refreshTickets() }
    val filtered = tickets.filter {
        val q = search.trim().lowercase(Locale("id", "ID"))
        q.isBlank() || listOf(it.name, it.username, it.subject, it.lastMessage, it.phone)
            .any { value -> value.lowercase(Locale("id", "ID")).contains(q) }
    }

    if (selected == null) {
        ChatInbox(
            modifier = modifier,
            tickets = filtered,
            search = search,
            onSearch = { search = it },
            filter = filter,
            onFilter = { filter = it },
            loading = loading,
            error = error,
            onRefresh = ::refreshTickets,
            onBackToDashboard = onBackToDashboard,
            onOpen = ::openTicket
        )
    } else {
        ChatConversation(
            modifier = modifier,
            ticket = selected!!,
            messages = messages,
            draft = draft,
            onDraft = { draft = it },
            onBack = { selected = null; draft = ""; showContactDetails = false; refreshTickets() },
            onContactDetails = { showContactDetails = true },
            onDismissContactDetails = { showContactDetails = false },
            showContactDetails = showContactDetails,
            onSend = ::sendMessage,
            loading = loading,
            sending = sending,
            error = error,
            onRefresh = { openTicket(selected!!) },
            onProcess = ::markSelectedProcessing,
            onResolve = ::resolveSelectedTicket,
            onClose = { showCloseConfirmation = true },
            onDelete = { showDeleteConfirmation = true },
            isSuperAdmin = isSuperAdmin,
            actionLoading = chatActionLoading
        )
    }
    if (showCloseConfirmation && selected?.status == "resolved") {
        AlertDialog(
            onDismissRequest = { if (!chatActionLoading) showCloseConfirmation = false },
            title = { Text("Tutup percakapan?") },
            text = { Text("Percakapan akan dipindahkan ke status Ditutup. Riwayat pesan tetap tersimpan dan hanya Super Admin yang dapat menghapusnya permanen.") },
            confirmButton = {
                Button(onClick = ::closeSelectedTicket, modifier = Modifier.heightIn(min = 48.dp), enabled = !chatActionLoading) {
                    Text(if (chatActionLoading) "Menutup..." else "Ya, Tutup", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            },
            dismissButton = {
                TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { showCloseConfirmation = false }, enabled = !chatActionLoading) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            }
        )
    }
    if (showDeleteConfirmation && selected?.status == "closed" && isSuperAdmin) {
        AlertDialog(
            onDismissRequest = { if (!chatActionLoading) showDeleteConfirmation = false },
            title = { Text("Hapus percakapan permanen?") },
            text = { Text("Seluruh riwayat pesan percakapan ini akan dihapus dan tidak dapat dipulihkan.") },
            confirmButton = {
                Button(modifier = Modifier.heightIn(min = 48.dp), 
                    onClick = ::deleteSelectedTicket,
                    enabled = !chatActionLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(if (chatActionLoading) "Menghapus..." else "Hapus permanen", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            },
            dismissButton = {
                TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { showDeleteConfirmation = false }, enabled = !chatActionLoading) { Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            }
        )
    }
}

@Composable
private fun ChatInbox(
    modifier: Modifier,
    tickets: List<AdminChatTicket>,
    search: String,
    onSearch: (String) -> Unit,
    filter: String,
    onFilter: (String) -> Unit,
    loading: Boolean,
    error: String?,
    onRefresh: () -> Unit,
    onBackToDashboard: () -> Unit,
    onOpen: (AdminChatTicket) -> Unit
) {
    Column(modifier.fillMaxSize().background(Color.White)) {
        Row(
            Modifier.fillMaxWidth().background(Teal).padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(modifier = Modifier.size(48.dp), onClick = onBackToDashboard) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Kembali ke dashboard", tint = Color.White)
            }
            Text("Chat", modifier = Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
            IconButton(modifier = Modifier.size(48.dp), onClick = onRefresh, enabled = !loading) {
                if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = Color.White)
                else Icon(Icons.Default.Refresh, contentDescription = "Muat ulang", tint = Color.White)
            }
        }
        OutlinedTextField(
            value = search,
            onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp).padding(top = 8.dp),
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            placeholder = { Text("Cari nama atau pesan", fontSize = 13.sp) },
            leadingIcon = { Text("⌕", color = Muted, fontSize = 22.sp) }
        )
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("" to "Semua", "new" to "Baru", "processing" to "Diproses", "resolved" to "Selesai", "closed" to "Ditutup").forEach { (value, label) ->
                FilterChip(
                    selected = filter == value,
                    onClick = { onFilter(value) },
                    label = { Text(label, fontSize = 10.sp) }
                )
            }
        }
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 16.dp))
        if (!loading && tickets.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Belum ada percakapan.", color = Muted, fontSize = 13.sp)
            }
        } else {
            LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                items(tickets, key = { it.id }) { ticket ->
                    ChatTicketRow(ticket = ticket, onClick = { onOpen(ticket) })
                    HorizontalDivider(color = Color(0xFFF0F1F2), thickness = 0.7.dp)
                }
            }
        }
    }
}

@Composable
private fun ChatTicketRow(ticket: AdminChatTicket, onClick: () -> Unit) {
    val displayName = ticket.name.ifBlank { ticket.username.ifBlank { "Member NcPulsa" } }
    val avatarColor = listOf(Color(0xFFE4F2EE), Color(0xFFEAF0FA), Color(0xFFFFF0E2))[displayName.length % 3]
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(49.dp).clip(CircleShape).background(avatarColor), contentAlignment = Alignment.Center) {
            Text(displayName.take(1).uppercase(), color = TealDark, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(displayName, color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f), maxLines = 1)
                Text(formatChatTime(ticket.lastMessageAt), color = Muted, fontSize = 10.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(ticket.lastMessage.ifBlank { ticket.subject.ifBlank { "Mulai percakapan" } }, color = Muted, fontSize = 12.sp, maxLines = 1, modifier = Modifier.weight(1f))
                StatusPill(ticket.status)
            }
        }
    }
}

@Composable
private fun ChatConversation(
    modifier: Modifier,
    ticket: AdminChatTicket,
    messages: List<AdminChatMessage>,
    draft: String,
    onDraft: (String) -> Unit,
    onBack: () -> Unit,
    onContactDetails: () -> Unit,
    onSend: () -> Unit,
    loading: Boolean,
    sending: Boolean,
    error: String?,
    onRefresh: () -> Unit,
    onDismissContactDetails: () -> Unit,
    showContactDetails: Boolean,
    onProcess: () -> Unit,
    onResolve: () -> Unit,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    isSuperAdmin: Boolean,
    actionLoading: Boolean
) {
    val listState = rememberLazyListState()
    val closed = ticket.status == "resolved" || ticket.status == "closed"
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }
    Column(modifier.fillMaxSize().imePadding().background(ChatCanvas)) {
        Row(
            Modifier.fillMaxWidth().background(Teal).padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = Color.White) }
            Box(Modifier.size(39.dp).clip(CircleShape).background(Color(0xFFE4F2EE)), contentAlignment = Alignment.Center) {
                Text(ticket.name.ifBlank { ticket.username }.take(1).uppercase(), color = TealDark, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(ticket.name.ifBlank { ticket.username.ifBlank { "Member NcPulsa" } }, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                Text("@${ticket.username} • ${ticket.status}", color = Color.White.copy(alpha = 0.88f), fontSize = 10.sp)
            }
            IconButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onContactDetails) {
                Icon(Icons.Default.Info, contentDescription = "Detail kontak", tint = Color.White)
            }
            IconButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onRefresh, enabled = !loading) {
                Icon(Icons.Default.Refresh, contentDescription = "Muat ulang pesan", tint = Color.White)
            }
        }
        if (error != null) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 11.sp, modifier = Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 14.dp, vertical = 5.dp))
        if (ticket.status != "closed") {
            Row(
                Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 14.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.End
            ) {
                if (ticket.status == "new") {
                    TextButton(onClick = onProcess, modifier = Modifier.heightIn(min = 48.dp), enabled = !actionLoading) {
                        Text(if (actionLoading) "Memproses..." else "Proses", color = TealDark, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
                if (ticket.status == "processing") {
                    TextButton(onClick = onResolve, modifier = Modifier.heightIn(min = 48.dp), enabled = !actionLoading) {
                        Text("Selesai", color = TealDark, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
                if (ticket.status == "resolved") {
                    TextButton(onClick = onClose, modifier = Modifier.heightIn(min = 48.dp), enabled = !actionLoading) {
                        Text(if (actionLoading) "Menutup..." else "Tutup", color = TealDark, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                    }
                }
            }
        } else if (isSuperAdmin) {
            Row(
                Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 14.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onDelete, modifier = Modifier.heightIn(min = 48.dp), enabled = !actionLoading) {
                    Text("Hapus permanen", color = MaterialTheme.colorScheme.error, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (messages.isEmpty() && !loading) item {
                Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada pesan di percakapan ini.", color = Muted, fontSize = 12.sp)
                }
            }
            items(messages, key = { it.id }) { message ->
                ChatMessageBubble(message)
            }
            if (loading) item { Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(Modifier.size(18.dp), color = Teal, strokeWidth = 2.dp) } }
        }
        if (closed) {
            Text(
                if (ticket.status == "resolved") "Percakapan selesai. Member perlu membuat chat baru untuk membalas." else "Percakapan telah ditutup.",
                modifier = Modifier.fillMaxWidth().background(Color.White).padding(14.dp),
                color = Muted, fontSize = 11.sp
            )
        } else {
            Row(
                Modifier.fillMaxWidth().background(Color(0xFFF7F8F8)).padding(horizontal = 9.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                BasicTextField(
                    value = draft,
                    onValueChange = onDraft,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp, max = 112.dp)
                        .clip(RoundedCornerShape(22.dp)).background(Color.White)
                        .border(1.dp, Line, RoundedCornerShape(22.dp)).padding(horizontal = 15.dp, vertical = 12.dp),
                    minLines = 1,
                    maxLines = 4,
                    textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontSize = 14.sp),
                    decorationBox = { inner ->
                        Box {
                            if (draft.isEmpty()) Text("Ketik pesan", color = Muted, fontSize = 14.sp)
                            inner()
                        }
                    }
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = onSend,
                    enabled = draft.isNotBlank() && !sending,
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(if (draft.isNotBlank() && !sending) Teal else Color(0xFFD4DDDA)).heightIn(min = 48.dp)
                ) {
                    if (sending) CircularProgressIndicator(Modifier.size(19.dp), color = Color.White, strokeWidth = 2.dp)
                    else Icon(Icons.Default.Send, contentDescription = "Kirim pesan", tint = Color.White)
                }
            }
        }
    }
    if (showContactDetails) {
        AlertDialog(
            onDismissRequest = onDismissContactDetails,
            title = { Text("Detail kontak", color = Ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ContactDetailRow("Nama", ticket.name.ifBlank { "Tidak tersedia" })
                    ContactDetailRow("Username", ticket.username.ifBlank { "Tidak tersedia" })
                    ContactDetailRow("Nomor HP", if (ticket.phone.isBlank()) "Tidak tersedia" else maskAdminPhone(ticket.phone))
                    ContactDetailRow("User ID", ticket.userId.ifBlank { "Tidak tersedia" })
                    ContactDetailRow("ID Percakapan", ticket.id)
                    ContactDetailRow("Subjek", ticket.subject.ifBlank { "Tidak ada subjek" })
                    ContactDetailRow("Status", ticket.status)
                }
            },
            confirmButton = {
                TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onDismissContactDetails) { Text("Tutup", color = TealDark, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            },
            containerColor = Color.White
        )
    }

}

@Composable
private fun ChatMessageBubble(message: AdminChatMessage) {
    val outgoing = message.senderType.equals("admin", ignoreCase = true)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (outgoing) Arrangement.End else Arrangement.Start) {
        Column(
            Modifier.widthIn(max = 300.dp).clip(
                RoundedCornerShape(
                    topStart = 14.dp, topEnd = 14.dp,
                    bottomStart = if (outgoing) 14.dp else 4.dp,
                    bottomEnd = if (outgoing) 4.dp else 14.dp
                )
            ).background(if (outgoing) OutgoingBubble else IncomingBubble)
                .border(0.5.dp, Color(0xFFE4E9E6), RoundedCornerShape(14.dp))
                .padding(horizontal = 11.dp, vertical = 8.dp)
        ) {
            if (message.message.isNotBlank()) {
                Text(message.message, color = Ink, fontSize = 13.sp)
            }
            Text(formatChatTime(message.createdAt), modifier = Modifier.align(Alignment.End).padding(top = 4.dp), color = Muted, fontSize = 9.sp)
        }
    }
}

@Composable
private fun StatusPill(status: String) {
    val label = when (status) {
        "new" -> "Baru"
        "processing" -> "Diproses"
        "resolved" -> "Selesai"
        "closed" -> "Ditutup"
        else -> status
    }
    Text(label, color = TealDark, fontSize = 9.sp, modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(Color(0xFFE7F5EF)).padding(horizontal = 7.dp, vertical = 3.dp))
}

private fun formatChatTime(value: String): String = runCatching {
    val instant = Instant.parse(value)
    DateTimeFormatter.ofPattern("HH:mm", Locale("id", "ID"))
        .withZone(ZoneId.of("Asia/Jakarta")).format(instant)
}.getOrDefault(value)


@Composable
private fun ContactDetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = Muted, fontSize = 10.sp)
        Text(value, color = Ink, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
