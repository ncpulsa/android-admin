package id.ncpulsa.admin.data.network

import id.ncpulsa.admin.data.auth.AdminSessionStore
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

internal data class AdminIdentity(val id: String, val username: String, val displayName: String, val role: String, val permissions: Set<String> = emptySet())
internal class AdminApiException(val statusCode: Int, override val message: String) : IOException(message)

/**
 * Short-lived, process-memory cache for non-critical admin list views.
 * Nothing is persisted to disk. Keys are scoped to a one-way hash of the
 * current admin session and cached JSON is copied on both read and write.
 */
private object AdminApiMemoryCache {
    private data class Entry(val expiresAtNanos: Long, val json: String)
    private val entries = ConcurrentHashMap<String, Entry>()
    private const val MAX_ENTRIES = 32

    fun getOrLoad(key: String, ttlMillis: Long, loader: () -> JSONObject): JSONObject {
        val now = System.nanoTime()
        val entry = entries.compute(key) { _, current ->
            if (current != null && current.expiresAtNanos > now) {
                current
            } else {
                val fresh = loader()
                Entry(System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(ttlMillis), fresh.toString())
            }
        } ?: throw IOException("Cache kategori tidak tersedia.")
        if (entries.size > MAX_ENTRIES) {
            val currentTime = System.nanoTime()
            entries.entries.removeIf { it.value.expiresAtNanos <= currentTime }
            while (entries.size > MAX_ENTRIES) {
                val keyToEvict = entries.keys.firstOrNull() ?: break
                entries.remove(keyToEvict)
            }
        }
        return JSONObject(entry.json)
    }

    fun clear() = entries.clear()
}

internal class AdminApiClient(private val sessionStore: AdminSessionStore) {
    // Reuse one thread pool and connection pool across all repositories/screens.
    // OkHttpClient is immutable and thread-safe; each request still reads the
    // session from its own AdminSessionStore before sending authenticated calls.
    private val http = sharedHttpClient

    fun login(usernameOrEmail: String, password: String): AdminIdentity {
        val response = execute("/api/auth/login", "POST",
            JSONObject().put("username", usernameOrEmail.trim()).put("password", password).toString(), false)
        return response.use { result ->
            val cookie = result.headers("Set-Cookie").firstOrNull { it.startsWith("np_session=") }
                ?.substringBefore(';')?.substringAfter("np_session=")
                ?.takeIf { it.length in 40..4096 && it.matches(Regex("[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+")) }
                ?: throw IOException("Server tidak mengirim sesi admin yang valid.")
            // The login response already contains the authenticated admin identity.
            // Validate it before saving the session and avoid a duplicate /auth/me call.
            val identity = parseAdmin(result.body?.string().orEmpty())
            AdminApiMemoryCache.clear()
            sessionStore.save(cookie)
            identity
        }
    }

    fun currentAdmin(): AdminIdentity {
        val response = execute("/api/auth/me", "GET", authenticated = true)
        return response.use { result ->
            JSONObject(result.body?.string().orEmpty()).getJSONObject("admin").toIdentity()
        }
    }

    fun dashboard(): JSONObject {
        val response = execute("/api/dashboard", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun users(limit: Int, offset: Int): JSONObject {
        require(limit in 1..100 && offset >= 0)
        val path = "/api/users?limit=$limit&offset=$offset"
        val response = execute(path, "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun permanentlyDeleteMember(id: String) {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        execute("/api/users/$id/permanent", "DELETE", authenticated = true).close()
    }

    fun updateUser(id: String, name: String, email: String, phone: String, level: String, status: String) {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        require(name.trim().length in 1..100 && email.length <= 190 && phone.length <= 32)
        require(level in setOf("user", "reseller", "agen") && status in setOf("active", "inactive", "blocked"))
        execute(
            "/api/users/$id",
            "PATCH",
            JSONObject().put("name", name.trim()).put("email", email.trim())
                .put("phone", phone.trim()).put("level", level).put("status", status).toString(),
            true
        ).close()
    }

    fun resetUserPassword(id: String, password: String) {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,128}")) && password.length in 8..128)
        execute("/api/users/$id/password", "POST", JSONObject().put("password", password).toString(), true).close()
    }

    fun unlockUserTransactionPin(id: String) {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        execute("/api/users/$id/transaction-pin/unlock", "POST", JSONObject().toString(), true).close()
    }

    fun resetUserTransactionPin(id: String) {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        execute("/api/users/$id/transaction-pin/reset", "POST", JSONObject().toString(), true).close()
    }

    fun transactions(limit: Int, offset: Int, status: String = ""): JSONObject {
        require(limit in 1..100 && offset >= 0)
        require(status.isBlank() || status in setOf("pending", "success", "failed"))
        val query = buildString {
            append("/api/transactions?limit=$limit&offset=$offset")
            if (status.isNotBlank()) append("&status=$status")
        }
        val response = execute(query, "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun createBankAccount(bankName: String, accountName: String, accountNumber: String, active: Boolean) {
        require(bankName.trim().length in 2..60 && accountName.trim().length in 2..100 && accountNumber.filterNot { it.isWhitespace() || it == '-' }.matches(Regex("\\d{5,30}")))
        val body = JSONObject().put("bank_name", bankName.trim()).put("account_name", accountName.trim())
            .put("account_number", accountNumber).put("is_active", active)
        execute("/api/bank-accounts", "POST", body.toString(), true).close()
    }

    fun updateBankAccount(id: String, bankName: String, accountName: String, accountNumber: String, active: Boolean) {
        require(id.isNotBlank() && bankName.trim().length in 2..60 && accountName.trim().length in 2..100 && accountNumber.filterNot { it.isWhitespace() || it == '-' }.matches(Regex("\\d{5,30}")))
        val body = JSONObject().put("bank_name", bankName.trim()).put("account_name", accountName.trim())
            .put("account_number", accountNumber).put("is_active", active)
        execute("/api/bank-accounts/$id", "PATCH", body.toString(), true).close()
    }

    fun bankAccounts(): JSONObject {
        val response = execute("/api/bank-accounts", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun sendPromotionBroadcast(title: String, message: String, imageUrl: String): JSONObject {
        require(title.trim().length in 1..80 && message.trim().length in 1..500)
        require(imageUrl.isBlank() || (imageUrl.startsWith("https://") && imageUrl.length <= 2048))
        val body = JSONObject().put("title", title.trim()).put("message", message.trim())
        if (imageUrl.isNotBlank()) body.put("image_url", imageUrl.trim())
        val response = execute("/api/promotions/notify", "POST", body.toString(), true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun deletePromotionHistory(id: String) {
        require(id.isNotBlank())
        execute("/api/promotions/$id", "DELETE", authenticated = true).close()
    }

    fun promotionHistory(): JSONObject {
        val response = execute("/api/promotions", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun liveTestOptions(): JSONObject {
        val response = execute("/api/admin/test-transactions/options", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun submitLiveTest(memberId:String,productCode:String,destination:String,requestId:String):JSONObject {
        require(memberId.isNotBlank() && productCode.isNotBlank() && destination.matches(Regex("[0-9A-Za-z.+-]{5,40}")))
        require(requestId.matches(Regex("[a-fA-F0-9-]{36}")))
        val body=JSONObject().put("member_id",memberId).put("product_code",productCode)
            .put("destination",destination).put("confirm",true).put("request_id",requestId)
        val response=execute("/api/admin/test-transactions/submit","POST",body.toString(),true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun plnPostpaidInquiry(productCode:String,destination:String):JSONObject {
        require(productCode.isNotBlank() && destination.matches(Regex("[0-9]{5,30}")))
        val body=JSONObject().put("product_code",productCode).put("destination",destination)
        val response=execute("/api/admin/test-transactions/pln-inquiry","POST",body.toString(),true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun previewLiveTest(memberId: String, productCode: String): JSONObject {
        require(memberId.isNotBlank() && productCode.isNotBlank())
        val response = execute("/api/admin/test-transactions/preview", "POST",
            JSONObject().put("member_id", memberId).put("product_code", productCode).toString(), true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun updateGoogleDriveConfig(clientId:String,clientSecret:String):JSONObject {
        require(clientId.matches(Regex("[0-9]+-[a-zA-Z0-9_-]+\\.apps\\.googleusercontent\\.com")) && (clientSecret.isBlank() || clientSecret.length in 10..512))
        val body=JSONObject().put("client_id",clientId.trim())
        if(clientSecret.isNotBlank()) body.put("client_secret",clientSecret)
        val response=execute("/api/drive/config","PUT",body.toString(),true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun googleDriveOAuthStartUrl(): String {
        val response = execute("/api/drive/oauth/start-url", "GET", authenticated = true)
        return response.use { result ->
            val url = JSONObject(result.body?.string().orEmpty()).optString("authorization_url")
            require(url.startsWith("https://accounts.google.com/o/oauth2/v2/auth?")) {
                "Server tidak mengirim URL otorisasi Google yang valid."
            }
            url
        }
    }

    fun disconnectGoogleDrive():JSONObject {
        val response=execute("/api/drive/disconnect","POST","{}",true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun googleDriveConfig(): JSONObject {
        val response = execute("/api/drive/config", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun googleDriveStatus(): JSONObject {
        val response = execute("/api/drive/status", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun createManagedAdmin(username: String, displayName: String, email: String, password: String, roleId: String) {
        require(username.matches(Regex("[A-Za-z0-9_.-]{3,40}")) && displayName.trim().length in 2..80 && password.length >= 12 && roleId.isNotBlank())
        val body = JSONObject().put("username", username.trim()).put("display_name", displayName.trim())
            .put("email", email.trim()).put("password", password).put("role_id", roleId)
        execute("/api/admin-management", "POST", body.toString(), true).close()
    }

    fun updateManagedAdmin(id: String, roleId: String, status: String) {
        require(id.isNotBlank() && roleId.isNotBlank() && status in setOf("active", "inactive", "blocked"))
        val body = JSONObject().put("role_id", roleId).put("status", status)
        execute("/api/admin-management/$id", "PATCH", body.toString(), true).close()
    }

    fun adminManagement(): JSONObject {
        val response = execute("/api/admin-management", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun supportAiSettings(): JSONObject {
        val response = execute("/api/support/ai-settings", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun updateSupportAiSettings(apiKey: String, enabled: Boolean): JSONObject {
        require(apiKey.isBlank() || apiKey.length in 20..500)
        val body = JSONObject().put("enabled", enabled)
        if (apiKey.isNotBlank()) body.put("api_key", apiKey)
        val response = execute("/api/support/ai-settings", "PUT", body.toString(), true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun testSupportAiConnection(): JSONObject {
        val response = execute("/api/support/ai-settings/test", "POST", "{}", true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun setIdentitySecuritySecret(secret:String):JSONObject {
        require(secret.length in 32..512)
        val response=execute("/api/identity-security/config","PUT",JSONObject().put("secret",secret).toString(),true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun identitySecurityStatus(): JSONObject {
        val response = execute("/api/identity-security/status", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun createOrResetDemoAccount(password:String):JSONObject {
        require(password.length in 8..128)
        val response=execute("/api/users/demo-account","POST",JSONObject().put("password",password).toString(),true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun demoAccountStatus(): JSONObject {
        val response = execute("/api/users/demo-account", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun accountDeletionRequests(status: String = "all"): JSONObject {
        require(status in setOf("all", "requested", "approved", "rejected", "completed"))
        val response = execute("/api/account-deletion-requests/?status=$status", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun decideAccountDeletion(id: String, decision: String, note: String) {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,128}")) && decision in setOf("approved", "rejected") && note.length <= 500)
        execute("/api/account-deletion-requests/$id/decision", "POST", JSONObject().put("decision", decision).put("note", note.trim()).toString(), true).close()
    }

    fun completeAccountDeletion(id: String) {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        execute("/api/account-deletion-requests/$id/complete", "POST", "{}", true).close()
    }

    fun addWhatsAppOtpProvider(name:String,type:String,endpoint:String,method:String,token:String,enabled:Boolean,priority:Int,authHeader:String,authPrefix:String,contentType:String,bodyTemplate:String,queryTemplate:String) {
        require(name.trim().isNotEmpty() && token.length in 1..2048 && type in setOf("fonnte","generic_http"))
        val url = if (type == "fonnte") "https://api.fonnte.com/send" else endpoint.trim()
        val httpMethod = if (type == "fonnte") "POST" else method.uppercase()
        require(type == "fonnte" || (url.startsWith("https://") && httpMethod in setOf("GET","POST")))
        val body = JSONObject().put("provider_name",name.trim()).put("provider_type",type).put("api_url",url)
             .put("method",httpMethod).put("token",token).put("enabled",enabled).put("priority",priority)
        if(type=="generic_http") body.put("auth_header",authHeader).put("auth_prefix",authPrefix).put("content_type",contentType).put("body_template",bodyTemplate).put("query_template",queryTemplate)
        execute("/api/whatsapp-otp/providers","POST",body.toString(),true).close()
    }

    fun updateWhatsAppOtpProvider(id:String,name:String,endpoint:String,method:String,token:String,enabled:Boolean,priority:Int,authHeader:String,authPrefix:String,contentType:String,bodyTemplate:String,queryTemplate:String) {
        require(id.isNotBlank() && name.trim().isNotEmpty() && (token.isBlank() || token.length in 10..2048))
        val body=JSONObject().put("provider_name",name.trim()).put("enabled",enabled).put("priority",priority)
        body.put("auth_header",authHeader).put("auth_prefix",authPrefix).put("content_type",contentType).put("body_template",bodyTemplate).put("query_template",queryTemplate)
        if(endpoint.isNotBlank()) body.put("api_url",endpoint.trim())
        if(method.isNotBlank()) body.put("method",method.uppercase())
        if(token.isNotBlank()) body.put("token",token)
        execute("/api/whatsapp-otp/providers/$id","PATCH",body.toString(),true).close()
    }

    fun deleteWhatsAppOtpProvider(id:String) {
        require(id.isNotBlank())
        execute("/api/whatsapp-otp/providers/$id","DELETE",authenticated=true).close()
    }

    fun testWhatsAppOtpProvider(phone:String):JSONObject {
        require(phone.filter(Char::isDigit).matches(Regex("628[1-9][0-9]{7,10}")))
        val response=execute("/api/whatsapp-otp/test","POST",JSONObject().put("phone",phone).toString(),true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun whatsappOtpProviders(): JSONObject {
        val response = execute("/api/whatsapp-otp/providers", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun updateEmailBridgeConfig(bridgeSecret: String): JSONObject {
        require(bridgeSecret.length >= 32 && bridgeSecret.length <= 512)
        val body = JSONObject().put("bridge_url", "https://ncpulsa.my.id/ncpulsa-mailer.php")
            .put("smtp_user", "noreply@ncpulsa.my.id").put("bridge_secret", bridgeSecret)
        val response = execute("/api/email/config", "PUT", body.toString(), true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun testEmailBridge(to: String): JSONObject {
        require(to.matches(Regex("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")))
        val response = execute("/api/email/test", "POST", JSONObject().put("to", to).toString(), true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun emailBridgeStatus(): JSONObject {
        val response = execute("/api/email/status", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun updateCustomerServiceNumber(number: String) {
        require(number.matches(Regex("62[0-9]{8,13}")))
        execute("/api/customer-service/number", "PUT", JSONObject().put("whatsapp_number", number).toString(), true).close()
    }

    fun customerServiceNumber(): JSONObject {
        val response = execute("/api/customer-service/number", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun digiflazzStatus(): JSONObject {
        val response = execute("/api/provider/digiflazz/status", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    /** Reads the balance through the existing server-side Digiflazz endpoint. */
    fun digiflazzBalance(): JSONObject {
        val response = execute("/api/provider/digiflazz/balance", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun setDigiflazzProduction(enabled:Boolean):JSONObject {
        val response=execute("/api/provider/digiflazz/control","PATCH",JSONObject().put("enabled",enabled).toString(),true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun updateDigiflazzWebhookId(webhookId:String):JSONObject {
        require(webhookId.matches(Regex("[A-Za-z0-9_-]{4,128}")))
        val response=execute("/api/provider/digiflazz/webhook/config","PATCH",JSONObject().put("webhookId",webhookId).toString(),true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun updateDigiflazzWebhookSecret(secret:String):JSONObject {
        require(secret.length in 32..512)
        val response=execute("/api/provider/digiflazz/webhook/secret","POST",JSONObject().put("secret",secret).toString(),true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun pingDigiflazzWebhook():JSONObject {
        val response=execute("/api/provider/digiflazz/webhook/ping","POST","{}",true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun digiflazzControl(): JSONObject {
        val response = execute("/api/provider/digiflazz/control", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun digiflazzCredentials(): JSONObject {
        val response = execute("/api/provider/digiflazz/credentials", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun digiflazzCallbackStatus(): JSONObject {
        val response = execute("/api/provider/digiflazz/callback/status", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun digiflazzLogs(): JSONObject {
        val response = execute("/api/provider/digiflazz/logs?limit=100", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun setDigiflazzDepositStatus(refId: String, status: String): JSONObject {
        require(refId.matches(Regex("(?i)nc\\d{5}")) && status in setOf("success", "failed"))
        val body = JSONObject().put("status", status)
        val response = execute(
            "/api/provider/digiflazz/deposit-tickets/$refId/status", "PATCH", body.toString(), true
        )
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun createDigiflazzDeposit(amount: Long, accountType: String, bank: String, ownerName: String): JSONObject {
        require(amount in 200_000L..1_000_000_000L)
        require(accountType in setOf("individual", "company"))
        val allowedBanks = if (accountType == "individual") setOf("Flip", "ShopeePay") else setOf("BCA", "MANDIRI", "BRI", "BNI")
        require(bank in allowedBanks && ownerName.trim().isNotEmpty())
        val body = JSONObject().put("amount", amount).put("account_type", accountType)
            .put("bank", bank).put("owner_name", ownerName.trim())
        val response = execute("/api/provider/digiflazz/deposit", "POST", body.toString(), true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun saveCatalogCredentials(username:String,apiKey:String):JSONObject {
        require(username.matches(Regex("[A-Za-z0-9_.-]{3,100}")) && (apiKey.isBlank() || apiKey.length in 8..256))
        val body=JSONObject().put("username",username.trim())
        if(apiKey.isNotBlank()) body.put("apiKey",apiKey)
        val response=execute("/api/provider/catalog/credentials","POST",body.toString(),true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun syncCatalog():JSONObject {
        val response=execute("/api/provider/catalog/sync","POST","{}",true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun catalogCredentials(): JSONObject {
        val response = execute("/api/provider/catalog/credentials", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun catalogLogs(): JSONObject {
        val response = execute("/api/provider/catalog/logs", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun createProduct(name: String, categoryId: String, cost: Long, selling: Long, sku: String, brand: String, pricingMode: String, status: String, productType: String, requiresIdentity: Boolean) {
        require(name.trim().isNotEmpty() && categoryId.isNotBlank() && cost >= 0 && selling >= cost)
        require(pricingMode in setOf("automatic", "manual") && status in setOf("active", "inactive"))
        val body = JSONObject().put("name", name.trim()).put("category_id", categoryId).put("cost_price", cost).put("selling_price", selling).put("provider_sku", sku.trim()).put("brand", brand.trim()).put("pricing_mode", pricingMode).put("status", status).put("product_type", productType).put("requires_identity_verification", requiresIdentity)
        execute("/api/products", "POST", body.toString(), true).close()
    }

    fun updateProduct(id: String, name: String, categoryId: String, cost: Long, selling: Long, brand: String, pricingMode: String, status: String, requiresIdentity: Boolean) {
        require(id.isNotBlank() && name.trim().isNotEmpty() && categoryId.isNotBlank() && cost >= 0 && selling >= cost)
        require(pricingMode in setOf("automatic", "manual") && status in setOf("active", "inactive"))
        val body = JSONObject().put("name", name.trim()).put("category_id", categoryId).put("cost_price", cost).put("selling_price", selling).put("brand", brand.trim()).put("pricing_mode", pricingMode).put("status", status).put("requires_identity_verification", requiresIdentity)
        execute("/api/products/$id", "PATCH", body.toString(), true).close()
    }

    fun updateCategory(id: String, name: String, slug: String, icon: String, sortOrder: Int, status: String?) {
        require(id.isNotBlank() && name.trim().isNotEmpty() && slug.matches(Regex("[a-z0-9]+(?:-[a-z0-9]+)*")) && sortOrder >= 0 && (status == null || status in setOf("active", "inactive")) )
        val body = JSONObject().put("name", name.trim()).put("slug", slug).put("icon", icon).put("sort_order", sortOrder)
        if (status != null) body.put("status", status)
        execute("/api/categories/$id", "PATCH", body.toString(), true).close()
    }
    fun products(limit: Int = 10, offset: Int = 0): JSONObject {
        require(limit in 1..100 && offset >= 0)
        val path = "/api/products?limit=$limit&offset=$offset"
        val response = execute(path, "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun categories(limit: Int = 10, offset: Int = 0): JSONObject {
        require(limit in 1..100 && offset >= 0)
        val path = "/api/categories?limit=$limit&offset=$offset"
        return cachedJson(path, 30_000) {
            val response = execute(path, "GET", authenticated = true)
            response.use { result -> JSONObject(result.body?.string().orEmpty()) }
        }
    }

    fun savePricingRule(scope: String, scopeId: String, level: String, markupType: String, markupValue: Long) {
        require(scope in setOf("default", "level", "product", "category", "brand"))
        require(markupType in setOf("fixed", "percent", "manual") && markupValue in 0..1_000_000_000L)
        val body = JSONObject().put("scope", scope).put("markup_type", markupType).put("markup_value", markupValue)
        if (scope == "level") body.put("level", level.trim())
        if (scope in setOf("product", "category", "brand")) body.put("scope_id", scopeId.trim())
        execute("/api/pricing/rules", "POST", body.toString(), true).close()
    }

    fun pricingRules(): JSONObject {
        val response = execute("/api/pricing/rules", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun transactionReportCsv(from:String,to:String):String {
        require(from.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) && to.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) && from <= to)
        val response=execute("/api/reports/transactions.csv?from=$from&to=$to","GET",authenticated=true)
        return response.use { result -> result.body?.string().orEmpty() }
    }

    fun reportSummary(from: String, to: String): JSONObject {
        require(from.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) && to.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
        val response = execute("/api/reports/summary?from=$from&to=$to", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun auditLogs(limit: Int = 50): JSONObject {
        require(limit in 1..200)
        val response = execute("/api/audit?limit=$limit", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun wallets(limit: Int = 10, offset: Int = 0, search: String = ""): JSONObject {
        require(limit in 1..100 && offset >= 0 && search.length <= 100)
        val encoded = java.net.URLEncoder.encode(search, "UTF-8")
        val response = execute("/api/wallets?limit=$limit&offset=$offset&search=$encoded", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun adjustWallet(userId: String, amount: Long, direction: String, reason: String): JSONObject {
        require(userId.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        require(amount in 1..1_000_000_000_000L && direction in setOf("credit", "debit"))
        require(reason.trim().length in 5..180)
        val response = execute(
            "/api/wallet/adjust",
            "POST",
            JSONObject().put("user_id", userId).put("amount", amount)
                .put("direction", direction).put("reason", reason.trim()).toString(),
            true
        )
        return response.use { JSONObject(it.body?.string().orEmpty()) }
    }

    fun updateCommissionSettings(user:Long,agen:Long,reseller:Long):JSONObject {
        require(listOf(user,agen,reseller).all { it in 0..1_000_000_000L })
        val body=JSONObject().put("user",user).put("agen",agen).put("reseller",reseller)
        val response=execute("/api/commissions/settings","PUT",body.toString(),true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun commissions(limit: Int = 100): JSONObject {
        require(limit in 1..200)
        val response = execute("/api/commissions?limit=$limit", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun identityVerifications(status: String = "pending", limit: Int = 100): JSONObject {
        require(status in setOf("pending", "approved", "rejected", "all"))
        require(limit in 1..200)
        val response = execute("/api/verification/list?status=$status&limit=$limit", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    /** Loads a private identity image through the authenticated Worker proxy; never caches it on disk. */
    fun identityVerificationPhoto(id: String, kind: String): ByteArray {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,128}")) && kind in setOf("ktp", "selfie"))
        val response = execute("/api/verification/$id/file/$kind", "GET", authenticated = true)
        return response.use { result ->
            val bytes = result.body?.bytes() ?: throw IOException("Foto identitas kosong dari server.")
            if (bytes.size !in 4..(8 * 1024 * 1024)) throw IOException("Ukuran foto identitas tidak valid.")
            if (bytes[0] != 0xff.toByte() || bytes[1] != 0xd8.toByte() || bytes[2] != 0xff.toByte()) {
                throw IOException("Dokumen identitas bukan gambar JPEG yang valid.")
            }
            bytes
        }
    }

    fun decideIdentityVerification(id: String, status: String, note: String) {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        require(status in setOf("approved", "rejected") && note.length <= 500)
        require(status != "rejected" || note.trim().length >= 3)
        execute(
            "/api/verification/$id/decision",
            "POST",
            JSONObject().put("status", status).put("note", note.trim()).toString(),
            true
        ).close()
    }

    fun deposits(limit: Int = 50, offset: Int = 0, status: String = "all"): JSONObject {
        require(limit in 1..100 && offset >= 0)
        require(status in setOf("all", "pending", "approved", "rejected", "cancelled", "expired"))
        val response = execute("/api/deposits?limit=$limit&offset=$offset&status=$status", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun decideDeposit(id: String, decision: String, note: String) {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        require(decision in setOf("approved", "rejected") && note.length <= 500)
        execute(
            "/api/deposits/$id/decision",
            "POST",
            JSONObject().put("decision", decision).put("note", note.trim()).toString(),
            true
        ).close()
    }

    fun chatTickets(limit: Int = 50, status: String = ""): JSONObject {
        require(limit in 1..100)
        require(status.isBlank() || status in setOf("new", "processing", "resolved", "closed"))
        val path = buildString {
            append("/api/support/tickets?limit=$limit")
            if (status.isNotBlank()) append("&status=$status")
        }
        val response = execute(path, "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun chatMessages(ticketId: String): JSONObject {
        require(ticketId.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        val response = execute("/api/support/tickets/$ticketId/messages", "GET", authenticated = true)
        return response.use { result -> JSONObject(result.body?.string().orEmpty()) }
    }

    fun replyToChat(ticketId: String, message: String) {
        require(ticketId.matches(Regex("[A-Za-z0-9_-]{1,128}")) && message.isNotBlank() && message.length <= 5000)
        execute(
            "/api/support/tickets/$ticketId/reply",
            "POST",
            JSONObject().put("message", message).toString(),
            true
        ).close()
    }

    fun resolveChatTicket(ticketId: String) {
        require(ticketId.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        execute("/api/support/tickets/$ticketId/resolve", "POST", JSONObject().toString(), true).close()
    }

    fun processChatTicket(ticketId: String) {
        require(ticketId.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        execute("/api/support/tickets/$ticketId/process", "POST", JSONObject().toString(), true).close()
    }

    fun closeChatTicket(ticketId: String) {
        require(ticketId.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        execute("/api/support/tickets/$ticketId/close", "POST", JSONObject().toString(), true).close()
    }

    fun permanentlyDeleteChatTicket(ticketId: String) {
        require(ticketId.matches(Regex("[A-Za-z0-9_-]{1,128}")))
        execute(
            "/api/support/tickets/$ticketId/permanent-delete",
            "DELETE",
            JSONObject().put("confirmation", "HAPUS PERMANEN").toString(),
            true
        ).close()
    }

    fun registerPushToken(token: String) {
        require(token.length in 100..4096 && !token.any { it.isWhitespace() })
        execute("/api/admin/push-token/", "POST",
            JSONObject().put("token", token).put("platform", "android").toString(), true).close()
    }

    fun revokePushToken(token: String?) {
        if (!token.isNullOrBlank()) execute("/api/admin/push-token/", "DELETE",
            JSONObject().put("token", token).toString(), true).close()
    }

    fun logout(token: String?) {
        runCatching { revokePushToken(token) }
        runCatching { execute("/api/auth/logout", "POST", "{}", true).close() }
        sessionStore.clear()
        AdminApiMemoryCache.clear()
    }

    private fun cachedJson(path: String, ttlMillis: Long, loader: () -> JSONObject): JSONObject {
        val cookie = sessionStore.read()
            ?: throw AdminApiException(401, "Sesi admin tidak tersedia. Silakan masuk kembali.")
        val sessionScope = MessageDigest.getInstance("SHA-256")
            .digest(cookie.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return AdminApiMemoryCache.getOrLoad("$sessionScope|$path", ttlMillis, loader)
    }

    private fun parseAdmin(json: String): AdminIdentity =
        JSONObject(json).getJSONObject("admin").toIdentity()

    private fun JSONObject.toIdentity(): AdminIdentity {
        val id = optString("id").trim()
        val username = optString("username").trim()
        require(id.isNotBlank() && username.isNotBlank()) {
            "Respons identitas admin dari server tidak lengkap."
        }
        return AdminIdentity(
            id = id,
            username = username,
            displayName = optString("display_name").trim().ifBlank { username },
            role = optString("role").trim().ifBlank { "Admin" },
            permissions = buildSet {
                val values = optJSONArray("permissions") ?: return@buildSet
                for (index in 0 until values.length()) {
                    val permission = values.optString(index).trim()
                    if (permission.isNotBlank()) add(permission)
                }
            }
        )
    }

    private fun execute(path: String, method: String, body: String? = null, authenticated: Boolean): okhttp3.Response {
        // Enforce role access centrally so no screen or repository can bypass it.
        // Super Admin may perform all actions. Admin Deposit may only decide member deposits.
        // Other roles remain read-only; session housekeeping is available to every role.
        val isReadOnlyMethod = method.equals("GET", ignoreCase = true) || method.equals("HEAD", ignoreCase = true)
        val isSessionMaintenance =
            (path == "/api/auth/logout" && method.equals("POST", ignoreCase = true)) ||
                (path == "/api/admin/push-token/" &&
                    (method.equals("POST", ignoreCase = true) || method.equals("DELETE", ignoreCase = true)))
        if (authenticated && !isReadOnlyMethod && !isSessionMaintenance) {
            val identity = currentAdmin()
            val isSuperAdmin = identity.role.equals("Super Admin", ignoreCase = true)
            val isDepositDecision = method.equals("POST", ignoreCase = true) &&
                Regex("^/api/deposits/[A-Za-z0-9_-]{1,128}/decision$").matches(path)
            val isDepositAdmin = identity.role.equals("Admin Deposit", ignoreCase = true)
            // Every authenticated admin role may reply to an active livechat.
            // Ticket status changes and permanent deletion remain restricted.
            val isChatReply = method.equals("POST", ignoreCase = true) &&
                Regex("^/api/support/tickets/[A-Za-z0-9_-]{1,128}/reply$").matches(path)
            if (!isSuperAdmin && !(isDepositAdmin && isDepositDecision) && !isChatReply) {
                AdminAccessDeniedSignal.notifyDenied()
                throw AdminApiException(403, "Anda belum Ada izin")
            }
        }
        val builder = Request.Builder().url(API_BASE + path)
            .header("Accept", "application/json").header("Origin", APP_ORIGIN)
            .header("Cache-Control", "no-store")
        if (authenticated) {
            val cookie = sessionStore.read()
                ?: throw AdminApiException(401, "Sesi admin tidak tersedia. Silakan masuk kembali.")
            builder.header("Cookie", "np_session=$cookie")
        }
        if (body != null) builder.header("Content-Type", JSON_MEDIA_TYPE.toString())
            .method(method, body.toRequestBody(JSON_MEDIA_TYPE))
        else builder.method(method, null)
        // Keep network internals and endpoint details out of the admin UI while offline.
        val response = try {
            http.newCall(builder.build()).execute()
        } catch (failure: IOException) {
            throw AdminApiException(0, "Anda sedang offline")
        }
        if (!response.isSuccessful) {
            val status = response.code
            response.close()
            if (status == 401) {
                sessionStore.clear()
                AdminApiMemoryCache.clear()
            }
            val safeMessage = when (status) {
                400 -> "Permintaan tidak valid. Periksa data yang dimasukkan."
                401 -> "Sesi admin tidak valid atau telah berakhir. Silakan masuk kembali."
                403 -> "Akun admin tidak memiliki izin untuk tindakan ini."
                404 -> "Layanan atau data yang diminta tidak ditemukan."
                429 -> "Terlalu banyak permintaan. Tunggu sebentar lalu coba lagi."
                in 500..599 -> "Server sedang mengalami kendala. Coba lagi nanti."
                else -> "Permintaan ke server gagal ($status)."
            }
            throw AdminApiException(status, safeMessage)
        }
        // Category metadata is the only response currently cached. Keep it warm
        // across unrelated admin writes (for example chat replies or deposit
        // decisions), and invalidate it only when category data itself changes.
        if (!method.equals("GET", ignoreCase = true) && path.startsWith("/api/categories")) {
            AdminApiMemoryCache.clear()
        }
        return response
    }

    private companion object {
        val sharedHttpClient: OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build()

        const val API_BASE = "https://ncpulsa-api.ncpulsa.workers.dev"
        const val APP_ORIGIN = "https://ncpulsa-admin-panel.pages.dev"
        val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
