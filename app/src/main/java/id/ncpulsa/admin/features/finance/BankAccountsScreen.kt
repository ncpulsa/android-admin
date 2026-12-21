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
import id.ncpulsa.admin.data.finance.AdminBankAccount
import id.ncpulsa.admin.data.finance.AdminFinanceRepository
import kotlinx.coroutines.launch

@Composable internal fun BankAccountsScreen(modifier:Modifier=Modifier){
 val context=LocalContext.current;val repo=remember(context){AdminFinanceRepository(context)};val scope=rememberCoroutineScope()
 var rows by remember{mutableStateOf<List<AdminBankAccount>>(emptyList())};var loading by remember{mutableStateOf(false)};var error by remember{mutableStateOf<String?>(null)}
 fun load(){scope.launch{loading=true;error=null;runCatching{repo.bankAccounts()}.onSuccess{rows=it}.onFailure{error=it.message?:"Rekening bank gagal dimuat."};loading=false}}
 LaunchedEffect(repo){load()}
 Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  FinanceHeader("Rekening Bank","Daftar rekening tujuan deposit • hanya baca",loading,::load)
  error?.let{Text(it,color=MaterialTheme.colorScheme.error,fontSize=12.sp)}
  LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(9.dp)){
   item{FinanceInfoCard("Ringkasan",listOf("Total rekening" to rows.size.toString(),"Aktif" to rows.count{it.active}.toString(),"Nonaktif" to rows.count{!it.active}.toString()),"Perubahan rekening tidak tersedia dari APK tahap ini.")}
   items(rows,key={it.id}){r->FinanceInfoCard(r.bankName,listOf(
    "Nama pemilik" to r.accountName,"Nomor rekening" to r.accountNumber,
    "Status" to if(r.active)"Aktif" else "Nonaktif","Dibuat" to r.createdAt
   ),"ID rekening: "+r.id)}
   if(rows.isEmpty()&&!loading&&error==null)item{Text("Belum ada rekening bank.",fontSize=11.sp)}
  }
 }
}
