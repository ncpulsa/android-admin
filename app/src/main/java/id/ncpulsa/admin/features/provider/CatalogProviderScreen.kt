package id.ncpulsa.admin.features.provider

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.Ink
import id.ncpulsa.admin.Line
import id.ncpulsa.admin.Muted
import id.ncpulsa.admin.Teal
import id.ncpulsa.admin.TealDark
import id.ncpulsa.admin.data.provider.AdminProviderRepository
import id.ncpulsa.admin.data.provider.CatalogProviderInfo
import id.ncpulsa.admin.data.provider.ProviderLog
import kotlinx.coroutines.launch

@Composable internal fun CatalogProviderScreen(modifier: Modifier = Modifier) {
    val context=LocalContext.current; val repo=remember(context){AdminProviderRepository(context)}; val scope=rememberCoroutineScope()
    var info by remember{mutableStateOf<CatalogProviderInfo?>(null)}; var logs by remember{mutableStateOf<List<ProviderLog>>(emptyList())}
    var loading by remember{mutableStateOf(false)}; var error by remember{mutableStateOf<String?>(null)}
    fun load(){scope.launch{loading=true;error=null;runCatching{repo.catalogSnapshot()}.onSuccess{info=it.first;logs=it.second}.onFailure{error=it.message?:"Informasi katalog gagal dimuat."};loading=false}}
    LaunchedEffect(repo){load()}
    Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
        Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("API Katalog Digiflazz",color=Ink,fontSize=21.sp,fontWeight=FontWeight.Bold);Text("Konfigurasi aman dan riwayat sinkronisasi",color=Muted,fontSize=10.sp)};if(loading)CircularProgressIndicator(Modifier.size(20.dp),color=Teal,strokeWidth=2.dp)else TextButton(onClick=::load){Text("Muat ulang",color=TealDark)}}
        error?.let{Text(it,color=MaterialTheme.colorScheme.error,fontSize=12.sp)}
        info?.let{data->
            LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(9.dp)){
                item{Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(14.dp),colors=CardDefaults.cardColors(containerColor=Color.White),border=BorderStroke(1.dp,Line)){Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){Text("Kredensial API Katalog",color=Ink,fontSize=14.sp,fontWeight=FontWeight.Bold);Text("Username: ${data.username.ifBlank{"-"}}",color=Ink,fontSize=12.sp);Text("API Key: ${if(data.configured)"Tersimpan dan terenkripsi" else "Belum dikonfigurasi"}",color=if(data.configured)TealDark else Muted,fontSize=12.sp,fontWeight=FontWeight.SemiBold);Text("Mode: ${data.mode} • Endpoint: ${data.endpoint}",color=Muted,fontSize=9.sp)}}}
                item{Text("Riwayat sinkronisasi",color=Ink,fontSize=14.sp,fontWeight=FontWeight.Bold)}
                if(logs.isEmpty())item{Text("Belum ada riwayat sinkronisasi.",color=Muted,fontSize=11.sp)}
                items(logs,key={it.id}){CatalogLogCard(it)}
                item{Text("Sinkronisasi dapat mengubah harga modal, harga jual otomatis, kategori, dan status provider. Tombol sinkronisasi serta pengubahan API Key tidak disediakan pada tahap ini.",color=Muted,fontSize=10.sp)}
            }
        }
        if (info == null && !loading && error == null) Text("Belum ada data katalog.", color = Muted)
    }
}
@Composable private fun CatalogLogCard(item:ProviderLog){Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Color.White),border=BorderStroke(1.dp,Line)){Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){Row(verticalAlignment=Alignment.CenterVertically){Text(item.status.uppercase(),Modifier.weight(1f),color=if(item.status=="success")TealDark else Ink,fontWeight=FontWeight.Bold,fontSize=11.sp);Text(item.createdAt,color=Muted,fontSize=9.sp)};if(item.summary.isNotBlank())Text(item.summary,color=Muted,fontSize=10.sp,maxLines=3)}}}
