package id.ncpulsa.admin.features.administration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.ncpulsa.admin.data.administration.AdminAdministrationRepository
import id.ncpulsa.admin.data.administration.ManagedAdmin
import id.ncpulsa.admin.data.administration.AdminRole
import kotlinx.coroutines.launch

@Composable internal fun AdminManagementScreen(modifier:Modifier=Modifier){
 val context=LocalContext.current;val repo=remember(context){AdminAdministrationRepository(context)};val scope=rememberCoroutineScope()
 var admins by remember{mutableStateOf<List<ManagedAdmin>>(emptyList())};var roles by remember{mutableStateOf<List<AdminRole>>(emptyList())}
 var loading by remember{mutableStateOf(false)};var error by remember{mutableStateOf<String?>(null)}
 fun load(){scope.launch{loading=true;error=null;runCatching{repo.admins()}.onSuccess{admins=it.first;roles=it.second}.onFailure{error=it.message?:"Daftar admin gagal dimuat."};loading=false}}
 LaunchedEffect(repo){load()}
 Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  AdministrationHeader("Manajemen Admin","Akun admin, role, dan status • hanya baca",loading,::load)
  error?.let{Text(it,color=MaterialTheme.colorScheme.error,fontSize=12.sp)}
  LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(9.dp)){
   item{AdministrationCard("Ringkasan",listOf("Total akun admin" to admins.size.toString(),"Role tersedia" to roles.size.toString(),"Admin aktif" to admins.count{it.status=="active"}.toString()),"Pengelolaan role/status dan pembuatan akun belum diaktifkan di APK.")}
   items(admins,key={it.id}){a->
    AdministrationCard(a.displayName.ifBlank{a.username},listOf(
     "Username" to a.username,"Email" to a.email,"Role" to a.roleName,
     "Status" to a.status,"Login terakhir" to a.lastLoginAt
    ),"Akun ID: "+a.id)
   }
   if(admins.isEmpty()&&!loading&&error==null)item{Text("Belum ada data admin.",fontSize=11.sp)}
  }
 }
}
