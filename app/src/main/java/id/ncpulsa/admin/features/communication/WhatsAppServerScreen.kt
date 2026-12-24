package id.ncpulsa.admin.features.communication

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal

/** Separate status page for a future WhatsApp OTP backup provider. */
@Composable
internal fun WhatsAppServerScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = Teal)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Server WhatsApp — OTP Cadangan",
                        color = Ink,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                }
                Text("Belum dikonfigurasi", color = Color(0xFF9A6700), fontWeight = FontWeight.SemiBold)
                Text(
                    "Provider cadangan belum terhubung ke API dan belum dapat mengirim OTP. Halaman ini hanya menampilkan status persiapan; tidak ada pengiriman yang diaktifkan.",
                    color = Muted,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = Teal)
                    Spacer(Modifier.width(8.dp))
                    Text("Aturan penggunaan cadangan", color = Ink, fontWeight = FontWeight.SemiBold)
                }
                Text("• OTP utama yang sekarang berjalan tetap menjadi jalur utama.", color = Ink, fontSize = 13.sp)
                Text("• Pengalihan ke WhatsApp cadangan dilakukan manual oleh admin pada tahap awal.", color = Ink, fontSize = 13.sp)
                Text("• Satu permintaan OTP hanya boleh dikirim melalui satu provider; tidak boleh terkirim ganda.", color = Ink, fontSize = 13.sp)
                Text("• Jika perangkat atau koneksi offline, provider cadangan berstatus tidak tersedia.", color = Ink, fontSize = 13.sp)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF7F8))
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = Color(0xFF17445A))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Provider WhatsApp OTP existing (termasuk Fonnte dan HTTP fallback), konfigurasi, kredensial, urutan failover, serta alur verifikasinya tidak disentuh oleh fitur ini. Pairing QR dan tombol aktif baru akan ditambahkan setelah transport yang aman dan kompatibel tersedia.",
                    color = Color(0xFF17445A),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
