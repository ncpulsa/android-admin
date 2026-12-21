package id.ncpulsa.admin

import androidx.compose.runtime.Composable
@Composable
internal fun ChatContent(title: String) {
    when (title) {
        "Chat" -> PreviewSection("Kotak masuk percakapan") {
            PreviewRecord("Nama anggota", "Cuplikan pesan terakhir", "Status", "Pesan Baru")
            PreviewRecord("Waktu pesan", "— WIB", "Belum dibaca", "—")
            PreviewChatBubble("Anggota", "Contoh area pesan dari anggota.")
            PreviewChatBubble("Admin", "Contoh balasan admin.", isAdmin = true)
            PreviewChatBubble("AI", "Balasan AI akan dibedakan secara visual.", isAi = true)
            PreviewActionHint("Status Selesai mengunci balasan anggota sesuai aturan server.")
        }
        "Setelan Chat" -> PreviewSection("Alur status chat") {
            PreviewRecord("Pesan Baru", "Percakapan masuk", "Diproses", "Admin menangani")
            PreviewRecord("Selesai", "Percakapan ditandai selesai", "Ditutup", "Percakapan ditutup")
            PreviewActionHint("Perbedaan status dan izin balas harus mengikuti kebijakan backend.")
        }
        else -> Unit
    }
}