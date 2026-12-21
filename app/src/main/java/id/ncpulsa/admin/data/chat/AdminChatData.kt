package id.ncpulsa.admin.data.chat

internal data class AdminChatTicket(
    val id: String,
    val userId: String,
    val subject: String,
    val status: String,
    val username: String,
    val name: String,
    val phone: String,
    val lastMessage: String,
    val lastMessageAt: String
)

internal data class AdminChatMessage(
    val id: String,
    val senderType: String,
    val senderId: String,
    val message: String,
    val attachmentKey: String,
    val createdAt: String
)
