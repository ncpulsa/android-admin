package id.ncpulsa.admin.data.chat

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Chat data access. Only explicit reply action writes a message; list and history are read-only. */
internal class AdminChatRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun loadTickets(status: String = ""): List<AdminChatTicket> = withContext(Dispatchers.IO) {
        val payload = api.chatTickets(50, status)
        payload.optJSONArray("items")?.let { rows ->
            (0 until rows.length()).mapNotNull { index ->
                val row = rows.optJSONObject(index) ?: return@mapNotNull null
                AdminChatTicket(
                    id = row.optString("id"),
                    userId = row.optString("user_id"),
                    subject = row.optString("subject"),
                    status = row.optString("status"),
                    username = row.optString("username"),
                    name = row.optString("name"),
                    phone = row.optString("phone"),
                    lastMessage = row.optString("last_message"),
                    lastMessageAt = row.optString("last_message_at")
                )
            }
        }.orEmpty()
    }

    suspend fun loadMessages(ticketId: String): List<AdminChatMessage> = withContext(Dispatchers.IO) {
        api.chatMessages(ticketId).optJSONArray("items")?.let { rows ->
            (0 until rows.length()).mapNotNull { index ->
                val row = rows.optJSONObject(index) ?: return@mapNotNull null
                AdminChatMessage(
                    id = row.optString("id"),
                    senderType = row.optString("sender_type"),
                    senderId = row.optString("sender_id"),
                    message = row.optString("message"),
                    createdAt = row.optString("created_at")
                )
            }
        }.orEmpty()
    }

    suspend fun currentAdminRole(): String = withContext(Dispatchers.IO) { api.currentAdmin().role }

    suspend fun markProcessing(ticketId: String) = withContext(Dispatchers.IO) {
        api.processChatTicket(ticketId)
    }

    suspend fun closeTicket(ticketId: String) = withContext(Dispatchers.IO) {
        api.closeChatTicket(ticketId)
    }

    suspend fun resolveTicket(ticketId: String) = withContext(Dispatchers.IO) {
        api.resolveChatTicket(ticketId)
    }

    suspend fun permanentlyDeleteTicket(ticketId: String) = withContext(Dispatchers.IO) {
        api.permanentlyDeleteChatTicket(ticketId)
    }

    suspend fun sendReply(ticketId: String, message: String) = withContext(Dispatchers.IO) {
        require(message.isNotBlank() && message.length <= 5000)
        api.replyToChat(ticketId, message.trim())
    }
}
