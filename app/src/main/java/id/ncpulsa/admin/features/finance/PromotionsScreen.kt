package id.ncpulsa.admin.features.finance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.finance.AdminFinanceRepository
import id.ncpulsa.admin.data.finance.PromoBroadcast
import kotlinx.coroutines.launch

@Composable internal fun PromotionsScreen(modifier:Modifier=Modifier){
 val context=LocalContext.current;val repo=remember(context){AdminFinanceRepository(context)};val scope=rememberCoroutineScope()
 var rows by remember{mutableStateOf<List<PromoBroadcast>>(emptyList())};var loading by remember{mutableStateOf(false)};var error by remember{mutableStateOf<String?>(null)}
 fun load(){scope.launch{loading=true;error=null;runCatching{repo.promoHistory()}.onSuccess{rows=it}.onFailure{error=it.message?:"Riwayat promo gagal dimuat."};loading=false}}
 LaunchedEffect(repo){load()}
 Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  FinanceHeader("Promo","Riwayat broadcast notifikasi member • hanya baca",loading,::load)
  Text("Catatan: backend saat ini menyediakan riwayat push broadcast, bukan pengelolaan kode voucher.",color=MaterialTheme.colorScheme.primary,fontSize=11.sp)
  error?.let{Text(it,color=MaterialTheme.colorScheme.error,fontSize=12.sp)}
  LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(9.dp)){
   item{FinanceInfoCard("Ringkasan",listOf("Total riwayat" to rows.size.toString(),"Terkirim" to rows.count{it.status=="sent"}.toString(),"Gagal" to rows.count{it.status=="failed"}.toString()),"Tidak ada notifikasi yang dikirim atau dihapus oleh layar ini.")}
   items(rows,key={it.id}){r->FinanceInfoCard(r.title,listOf(
    "Status" to r.status,"Channel" to r.channel,"Waktu" to r.createdAt
   ),r.message)}
   if(rows.isEmpty()&&!loading&&error==null)item{Text("Belum ada riwayat broadcast.",fontSize=11.sp)}
  }
 }
}
