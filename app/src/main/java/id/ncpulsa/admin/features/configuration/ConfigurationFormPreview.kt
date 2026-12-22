package id.ncpulsa.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun ConfigurationFormPreview(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fields = when (title) {
        "Provider" -> listOf("Nama provider", "URL endpoint", "Metode request", "Prioritas", "Status")
        "WhatsApp OTP" -> listOf("Nama provider", "URL endpoint", "Metode POST / GET", "Nama field nomor", "Nama field pesan", "Token API")
        "WhatsApp CS" -> listOf("Nama provider", "URL endpoint", "Metode POST / GET", "Nomor layanan", "Token API")
        "Email SMTP" -> listOf("Host SMTP", "Port", "Username", "Email pengirim", "Password SMTP", "Keamanan TLS / SSL")
        "Google Drive" -> listOf("Folder ID", "Email layanan", "Status akses")
        "Setelan Chat" -> listOf("Pesan sambutan", "Pesan di luar jam layanan", "Batas sesi (menit)", "Aturan setelah status selesai")
        "Rekening Bank" -> listOf("Nama bank", "Nama pemilik", "Nomor rekening", "Status")
        "Wallet" -> listOf("Nama wallet", "Nomor tujuan", "Nama pemilik", "Status")
        "Keamanan Identitas" -> listOf("Masa akses dokumen (menit)", "Kebijakan masking NIK", "Akses dokumen")
        else -> listOf("Email akun demo", "Status akun", "Masa berlaku")
    }
    val values = remember(title) { mutableStateListOf<String>().apply { repeat(fields.size) { add("") } } }
    var showInfo by remember(title) { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Kembali ke $title", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            }
            Text("Formulir $title", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Ink)
            Text("Contoh tata letak input. Isian hanya berada di memori layar dan tidak disimpan.", fontSize = 12.sp, color = Muted)
        }
        item {
            PreviewSection("Konfigurasi") {
                fields.forEachIndexed { index, field ->
                    val secret = field.contains("Token", true) || field.contains("Password", true)
                    OutlinedTextField(
                        value = values[index],
                        onValueChange = { values[index] = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(field) },
                        singleLine = true,
                        visualTransformation = if (secret) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
                        keyboardOptions = if (field.contains("Port") || field.contains("menit")) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
                        shape = RoundedCornerShape(10.dp)
                    )
                }
                Button(
                    onClick = { showInfo = true },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Tinjau penyimpanan", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                }
            }
        }
        item {
            PreviewNotice("Tidak ada kredensial nyata. Tombol hanya menampilkan informasi; tidak mengirim request dan tidak menyimpan perubahan.")
        }
    }

    if (showInfo) {
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text("Penyimpanan belum tersedia") },
            text = { Text("Formulir $title masih dalam mode desain. Nilai tidak dikirim ke API NcPulsa dan akan hilang saat layar ditutup.") },
            confirmButton = {
                TextButton(modifier = Modifier.heightIn(min = 48.dp), onClick = { showInfo = false }) { Text("Mengerti", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) }
            }
        )
    }
}
