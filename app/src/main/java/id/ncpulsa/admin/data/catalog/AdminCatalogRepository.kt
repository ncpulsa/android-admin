package id.ncpulsa.admin.data.catalog

import android.content.Context
import id.ncpulsa.admin.data.auth.AdminSessionStore
import id.ncpulsa.admin.data.network.AdminApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal class AdminCatalogRepository(context: Context) {
    private val api = AdminApiClient(AdminSessionStore(context.applicationContext))

    suspend fun products(limit: Int = 50, offset: Int = 0): AdminCatalogPage<AdminProduct> = withContext(Dispatchers.IO) {
        val json = api.products(limit, offset)
        val categories = api.categories(100, 0).optJSONArray("items")
        val categoryNames = buildMap {
            if (categories != null) for (i in 0 until categories.length()) {
                val row = categories.optJSONObject(i) ?: continue
                put(row.optString("id"), row.optString("name"))
            }
        }
        val rows = json.optJSONArray("items")
        val items = rows?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val r = arr.optJSONObject(i) ?: return@mapNotNull null
            AdminProduct(
                id = r.optString("id"), name = r.optString("name"), sku = r.optString("provider_sku"),
                brand = r.optString("brand"), categoryId = categoryNames[r.optString("category_id")] ?: r.optString("category_id"),
                costPrice = r.optLong("cost_price"), sellingPrice = r.optLong("selling_price"),
                effectivePrice = r.optLong("effective_selling_price", r.optLong("selling_price")),
                margin = r.optLong("effective_margin"), pricingMode = r.optString("pricing_mode"),
                status = r.optString("status"), productType = r.optString("product_type"),
                providerActive = r.optInt("provider_active", 1) == 1,
                availability = r.optString("availability_status"), stock = r.optString("availability_stock"),
                requiresIdentityVerification = r.optInt("requires_identity_verification") == 1
            )
        } }.orEmpty()
        AdminCatalogPage(items, json.optInt("limit", limit), json.optInt("offset", offset))
    }

    suspend fun categories(limit: Int = 50, offset: Int = 0): AdminCatalogPage<AdminCategory> = withContext(Dispatchers.IO) {
        val json = api.categories(limit, offset)
        val rows = json.optJSONArray("items")
        val items = rows?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val r = arr.optJSONObject(i) ?: return@mapNotNull null
            AdminCategory(r.optString("id"), r.optString("name"), r.optString("slug"),
                r.optString("icon"), r.optInt("sort_order"), r.optString("status"))
        } }.orEmpty()
        AdminCatalogPage(items, json.optInt("limit", limit), json.optInt("offset", offset))
    }

    suspend fun pricingRules(): List<AdminPricingRule> = withContext(Dispatchers.IO) {
        val rows = api.pricingRules().optJSONArray("items")
        rows?.let { arr -> (0 until arr.length()).mapNotNull { i ->
            val r = arr.optJSONObject(i) ?: return@mapNotNull null
            AdminPricingRule(r.optString("id"), r.optString("scope"), r.optString("scope_id"),
                r.optString("level"), r.optString("markup_type"), r.optLong("markup_value"), r.optString("updated_at"))
        } }.orEmpty()
    }
}
