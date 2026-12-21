package id.ncpulsa.admin.features.communication

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.data.communication.AdminCommunicationRepository
import id.ncpulsa.admin.data.communication.WhatsAppOtpProvider
import kotlinx.coroutines.launch

@Composable internal fun WhatsAppOtpScreen(modifier: Modifier = Modifier) {
    val context=LocalContext.current; val repo=remember(context){AdminCommunicationRepository(context)}; val scope=rememberCoroutineScope()
    var providers by remember{mutableStateOf<List<WhatsAppOtpProvider>>(emptyList())}
    var loading by remember{mutableStateOf(false)}; var error by remember{mutableStateOf<String?>(null)}
    fun load(){scope.launch{loading=true;error=null;runCatching{repo.otpProviders()}.onSuccess{providers=it}.onFailure{error=it.message?: "Pengaturan OTP gagal dimuat."};loading=false}}
    LaunchedEffect(repo){load()}
    Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
        CommunicationScreenHeader("WhatsApp OTP","Multi-provider dan urutan failover • hanya baca",loading,::load)
        error?.let{Text(it,color=MaterialTheme.colorScheme.error,fontSize=12.sp)}
        LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(9.dp)){
            item{CommunicationInfoCard("Ringkasan",listOf("Jumlah provider" to providers.size.toString(),"Provider aktif" to providers.count{it.enabled}.toString(),"Strategi" to "Prioritas terendah lebih dahulu"),"Token dan API Key tidak pernah diminta atau ditampilkan pada layar ini.")}
            if(providers.isEmpty()&&!loading&&error==null)item{Text("Belum ada provider OTP yang terdaftar.",color=Muted,fontSize=11.sp)}
            items(providers,key={it.id}){provider->
                CommunicationInfoCard(provider.name,listOf(
                    "Jenis" to provider.type,
                    "Status" to if(provider.enabled)"Aktif" else "Nonaktif",
                    "Prioritas" to provider.priority.toString(),
                    "Metode" to provider.method,
                    "Token" to if(provider.tokenSaved)"Tersimpan (rahasia)" else "Belum tersimpan",
                    "Endpoint" to provider.endpoint
                ),"Konfigurasi tidak dapat diubah dari layar baca-saja ini.")
            }
        }
    }
}
