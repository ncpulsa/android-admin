package id.ncpulsa.admin.features.administration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import id.ncpulsa.admin.ui.components.NcPulsaAlertDialog as AlertDialog
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.administration.AdminAdministrationRepository
import id.ncpulsa.admin.LocalAdminReloadSignal
import id.ncpulsa.admin.data.administration.AccountDeletionRequest
import kotlinx.coroutines.launch

@Composable internal fun AccountDeletionScreen(modifier:Modifier=Modifier){
 val context=LocalContext.current;val repo=remember(context){AdminAdministrationRepository(context)};val reloadSignal=LocalAdminReloadSignal.current;val scope=rememberCoroutineScope()
 var rows by remember{mutableStateOf<List<AccountDeletionRequest>>(emptyList())};var status by remember{mutableStateOf("all")};var page by remember{mutableStateOf(0)}
 var loading by remember{mutableStateOf(false)};var error by remember{mutableStateOf<String?>(null)}
 var isSuperAdmin by remember{mutableStateOf(false)}
 var selected by remember{mutableStateOf<AccountDeletionRequest?>(null)};var decision by remember{mutableStateOf("")};var note by remember{mutableStateOf("")};var deletionAcknowledged by remember{mutableStateOf(false)};var actionLoading by remember{mutableStateOf(false)};var message by remember{mutableStateOf<String?>(null)}
 fun load(){
  if(!isSuperAdmin){rows=emptyList();return}
  scope.launch{loading=true;error=null;runCatching{repo.deletionRequests(status)}.onSuccess{rows=it}.onFailure{error=it.message?:"Permintaan penghapusan gagal dimuat."};loading=false}
 }
 LaunchedEffect(repo){runCatching{repo.currentAdminRole()}.onSuccess{isSuperAdmin=it=="Super Admin"}.onFailure{rows=emptyList();error=it.message?:"Peran admin gagal diverifikasi."}}
 LaunchedEffect(status,reloadSignal,isSuperAdmin){page=0;if(isSuperAdmin)load() else rows=emptyList()}
 val filters=listOf("all" to "Semua","requested" to "Menunggu","approved" to "Disetujui","rejected" to "Ditolak","completed" to "Selesai")
 val pageCount=((rows.size+9)/10).coerceAtLeast(1)
 val visibleRows=rows.drop(page*10).take(10)
 Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp)){
  
  message?.let{Text(it,color=MaterialTheme.colorScheme.primary,fontSize=11.sp)}
  Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(5.dp)){filters.forEach{(value,label)->FilterChip(selected=status==value,onClick={status=value;page=0},label={Text(label,fontSize=10.sp)})}}
  error?.let{Text(it,color=MaterialTheme.colorScheme.error,fontSize=12.sp)}
  LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(9.dp)){
   item{AdministrationCard("Ringkasan hasil",listOf("Jumlah permintaan" to rows.size.toString(),"Menunggu" to rows.count{it.status=="requested"}.toString(),"Disetujui" to rows.count{it.status=="approved"}.toString(),"Selesai" to rows.count{it.status=="completed"}.toString()),"Super Admin dapat meninjau, menyetujui/menolak, lalu menyelesaikan anonimisasi setelah seluruh kewajiban akun terpenuhi.")}
   items(visibleRows,key={it.id}){r->
    AdministrationCard(r.name.ifBlank{r.username},listOf(
     "Username" to r.username,"Email" to r.email,"Telepon" to r.phone,"Status" to r.status,
     "Saldo wallet" to formatAdminCurrency(r.walletBalance),
     "Saldo komisi" to formatAdminCurrency(r.commissionBalance),
     "Diminta" to r.requestedAt,"Ditinjau" to r.reviewedAt,"Selesai" to r.completedAt,
     "Alasan" to r.reason,"Catatan admin" to r.adminNote
    ),"ID permintaan: "+r.id)
    if(isSuperAdmin && r.status=="requested"){
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)){
      OutlinedButton(onClick={selected=r;decision="rejected";note=""},modifier=Modifier.weight(1f).heightIn(min = 48.dp)){Text("Tolak", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)}
      Button(onClick={selected=r;decision="approved";note=""},modifier=Modifier.weight(1f).heightIn(min = 48.dp)){Text("Setujui", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)}
     }
    } else if(isSuperAdmin && r.status=="approved"){
     Button(onClick={selected=r;decision="complete";deletionAcknowledged=false},modifier=Modifier.fillMaxWidth().heightIn(min = 48.dp),colors=ButtonDefaults.buttonColors(containerColor=MaterialTheme.colorScheme.error)){Text("Selesaikan anonimisasi", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)}
    }
   }
   if(rows.isEmpty()&&!loading&&error==null)item{Text("Tidak ada permintaan pada filter ini.",fontSize=11.sp)}
  }
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=androidx.compose.ui.Alignment.CenterVertically){
   OutlinedButton(modifier = Modifier.heightIn(min = 48.dp), onClick={page=(page-1).coerceAtLeast(0)},enabled=page>0&&!loading){Text("<", fontSize = 20.sp)}
   Text("${page+1}/$pageCount",fontSize=10.sp)
   Button(modifier = Modifier.heightIn(min = 48.dp), onClick={page=(page+1).coerceAtMost(pageCount-1)},enabled=page<pageCount-1&&!loading){Text(">", fontSize = 20.sp)}
  }
 }
 if(selected!=null){
  val target=selected!!
  val completing=decision=="complete"
  AlertDialog(
   onDismissRequest={if(!actionLoading)selected=null},
   title={Text(when(decision){"approved"->"Setujui permintaan?";"rejected"->"Tolak permintaan?";else->"Selesaikan anonimisasi akun?"})},
   text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
    Text(target.name.ifBlank{target.username}+" • @"+target.username)
    if(completing) {
     Text("Tindakan ini akan menganonimkan profil dan menghapus dokumen identitas dari Google Drive. Riwayat transaksi serta catatan keuangan TIDAK dihapus. Pastikan saldo wallet dan komisi sudah nol serta seluruh kewajiban akun telah diselesaikan.",color=MaterialTheme.colorScheme.error)
     Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
      Checkbox(checked=deletionAcknowledged,onCheckedChange={deletionAcknowledged=it})
      Text("Saya memahami konsekuensi anonimisasi dan penghapusan dokumen identitas.")
     }
    } else OutlinedTextField(value=note,onValueChange={if(it.length<=500)note=it},label={Text("Catatan admin (opsional)")},minLines=2,maxLines=4)
   }},
   confirmButton={Button(modifier = Modifier.heightIn(min = 48.dp), enabled=!actionLoading && (!completing || deletionAcknowledged),onClick={
    scope.launch{
     actionLoading=true
     runCatching{if(completing)repo.completeDeletion(target.id) else repo.decideDeletion(target.id,decision,note)}
      .onSuccess{message=when(decision){"approved"->"Permintaan disetujui dan akses akun dikunci.";"rejected"->"Permintaan penghapusan ditolak.";else->"Anonimisasi profil dan penghapusan dokumen identitas selesai. Riwayat keuangan tetap disimpan."};selected=null;deletionAcknowledged=false;load()}
      .onFailure{error=it.message?:"Tindakan gagal diproses."}
     actionLoading=false
    }
   },colors=ButtonDefaults.buttonColors(containerColor=if(completing)MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)){
    Text(if(actionLoading)"Memproses..." else when(decision){"approved"->"Ya, Setujui";"rejected"->"Ya, Tolak";else->"Ya, anonimisasi akun"}, maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
   }},
   dismissButton={TextButton(modifier = Modifier.heightIn(min = 48.dp), enabled=!actionLoading,onClick={selected=null}){Text("Batal", maxLines = 1, softWrap = false, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)}}
  )
 }

}
