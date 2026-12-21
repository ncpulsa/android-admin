package id.ncpulsa.admin.data.finance

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

internal class AdminFinanceRepository(context:Context){
 private val api=AdminApiClient(AdminSessionStore(context.applicationContext))
 suspend fun createBankAccount(bankName:String,accountName:String,accountNumber:String,active:Boolean) = withContext(Dispatchers.IO) {
  api.createBankAccount(bankName,accountName,accountNumber,active)
 }
 suspend fun updateBankAccount(id:String,bankName:String,accountName:String,accountNumber:String,active:Boolean) = withContext(Dispatchers.IO) {
  api.updateBankAccount(id,bankName,accountName,accountNumber,active)
 }
 suspend fun bankAccounts():List<AdminBankAccount> = withContext(Dispatchers.IO){
  val rows=api.bankAccounts().optJSONArray("items")
  rows?.let{a->(0 until a.length()).mapNotNull{i->val r=a.optJSONObject(i)?:return@mapNotNull null
   AdminBankAccount(r.optString("id"),r.optString("bank_name"),r.optString("account_number"),
    r.optString("account_name"),r.optInt("is_active")==1,r.optString("created_at"),r.optString("updated_at"))
  }}.orEmpty()
 }
 suspend fun sendPromo(title:String,message:String,imageUrl:String):JSONObject = withContext(Dispatchers.IO) {
  api.sendPromotionBroadcast(title,message,imageUrl)
 }
 suspend fun deletePromo(id:String) = withContext(Dispatchers.IO) { api.deletePromotionHistory(id) }
 suspend fun promoHistory():List<PromoBroadcast> = withContext(Dispatchers.IO){
  val rows=api.promotionHistory().optJSONArray("items")
  rows?.let{a->(0 until a.length()).mapNotNull{i->val r=a.optJSONObject(i)?:return@mapNotNull null
   PromoBroadcast(r.optString("id"),r.optString("title"),r.optString("message"),
    r.optString("channel"),r.optString("status"),r.optString("created_at"))
  }}.orEmpty()
 }
 suspend fun liveOptions():Pair<List<LiveTestMember>,List<LiveTestProduct>> = withContext(Dispatchers.IO){
  val json=api.liveTestOptions()
  val members=json.optJSONArray("members")?.let{a->(0 until a.length()).mapNotNull{i->val r=a.optJSONObject(i)?:return@mapNotNull null
   LiveTestMember(r.optString("id"),r.optString("username"),r.optString("name"),r.optLong("balance"))
  }}.orEmpty()
  val products=json.optJSONArray("products")?.let{a->(0 until a.length()).mapNotNull{i->val r=a.optJSONObject(i)?:return@mapNotNull null
   LiveTestProduct(r.optString("id"),r.optString("provider_sku"),r.optString("name"),r.optString("brand"),
    r.optLong("cost_price"),r.optLong("selling_price"),r.optString("product_type"))
  }}.orEmpty()
  members to products
 }
 suspend fun submitLiveTest(memberId:String,productCode:String,destination:String,requestId:String):JSONObject = withContext(Dispatchers.IO) {
  api.submitLiveTest(memberId,productCode,destination,requestId)
 }
 suspend fun plnInquiry(productCode:String,destination:String):JSONObject = withContext(Dispatchers.IO) {
  api.plnPostpaidInquiry(productCode,destination)
 }
 suspend fun preview(memberId:String,productCode:String):LiveTestQuote = withContext(Dispatchers.IO){
  val r=api.previewLiveTest(memberId,productCode)
  val p=r.optJSONObject("product")?:JSONObject()
  LiveTestQuote(p.optString("name"),p.optString("code"),r.optLong("cost"),r.optLong("selling"),
   r.optLong("profit"),r.optLong("balance"),r.optBoolean("sufficient"))
 }
}
