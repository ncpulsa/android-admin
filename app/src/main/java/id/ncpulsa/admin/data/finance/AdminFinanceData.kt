package id.ncpulsa.admin.data.finance

internal data class AdminBankAccount(
    val id:String,val bankName:String,val accountNumber:String,val accountName:String,
    val active:Boolean,val createdAt:String,val updatedAt:String
)
internal data class PromoBroadcast(
    val id:String,val title:String,val message:String,val channel:String,
    val status:String,val createdAt:String
)
internal data class LiveTestMember(val id:String,val username:String,val name:String,val balance:Long)
internal data class LiveTestProduct(
    val id:String,val code:String,val name:String,val brand:String,
    val costPrice:Long,val sellingPrice:Long,val type:String
)
internal data class LiveTestQuote(
    val productName:String,val productCode:String,val cost:Long,val selling:Long,
    val profit:Long,val balance:Long,val sufficient:Boolean
)
