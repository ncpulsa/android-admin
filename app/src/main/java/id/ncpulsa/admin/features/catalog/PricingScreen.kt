package id.ncpulsa.admin.features.catalog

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
import id.ncpulsa.admin.data.catalog.AdminCatalogRepository
import id.ncpulsa.admin.data.catalog.AdminPricingRule
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable internal fun PricingScreen(modifier:Modifier=Modifier){
 val context=LocalContext.current;val repo=remember(context){AdminCatalogRepository(context)};val scope=rememberCoroutineScope();var rules by remember{mutableStateOf<List<AdminPricingRule>>(emptyList())};var loading by remember{mutableStateOf(false)};var error by remember{mutableStateOf<String?>(null)}
 fun load(){scope.launch{loading=true;error=null;runCatching{repo.pricingRules()}.onSuccess{rules=it}.onFailure{error=it.message?:"Aturan harga gagal dimuat."};loading=false}}
 LaunchedEffect(repo){load()}
 Column(modifier.fillMaxSize().padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
  Row(verticalAlignment=Alignment.CenterVertically){Column(Modifier.weight(1f)){Text("Aturan Harga",color=Ink,fontSize=21.sp,fontWeight=FontWeight.Bold);Text("Markup dan aturan harga aktif/tersimpan • hanya baca",color=Muted,fontSize=10.sp)};if(loading)CircularProgressIndicator(Modifier.size(20.dp),color=Teal,strokeWidth=2.dp)else TextButton(onClick=::load){Text("Muat ulang",color=Teal)}}
  Text("Urutan prioritas harga: level, produk, kategori, merek, lalu default. Harga khusus anggota dapat memiliki prioritas tersendiri.",color=Muted,fontSize=10.sp)
  error?.let{Text(it,color=MaterialTheme.colorScheme.error,fontSize=12.sp)}
  LazyColumn(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(8.dp)){
   if(!loading&&rules.isEmpty()&&error==null)item{Text("Belum ada aturan harga tersimpan.",color=Muted)}
   items(rules,key={it.id}){PricingRuleCard(it)}
  }
 }
}
@Composable private fun PricingRuleCard(item:AdminPricingRule){Card(Modifier.fillMaxWidth(),shape=RoundedCornerShape(12.dp),colors=CardDefaults.cardColors(containerColor=Color.White),border=BorderStroke(1.dp,Line)){Column(Modifier.padding(13.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){Text(item.scope.uppercase(),color=Ink,fontSize=12.sp,fontWeight=FontWeight.Bold);Text("Target: ${item.scopeId.ifBlank{item.level.ifBlank{"Semua"}}}",color=Muted,fontSize=10.sp);Text("Markup: ${item.markupType} • ${formatMarkup(item)}",color=Ink,fontSize=13.sp,fontWeight=FontWeight.SemiBold);Text("Diperbarui: ${item.updatedAt}",color=Muted,fontSize=9.sp)}}}
private fun formatMarkup(item:AdminPricingRule):String=if(item.markupType=="percent")"${item.markupValue}%" else "Rp "+NumberFormat.getIntegerInstance(Locale("id","ID")).format(item.markupValue)
