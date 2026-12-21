package id.ncpulsa.admin.data.catalog

internal data class AdminProduct(
    val id: String, val name: String, val sku: String, val brand: String, val categoryId: String, val categoryName: String,
    val costPrice: Long, val sellingPrice: Long, val effectivePrice: Long, val margin: Long,
    val pricingMode: String, val status: String, val productType: String,
    val providerActive: Boolean, val availability: String, val stock: String,
    val requiresIdentityVerification: Boolean
)
internal data class AdminCategory(
    val id: String, val name: String, val slug: String, val icon: String,
    val sortOrder: Int, val status: String
)
internal data class AdminPricingRule(
    val id: String, val scope: String, val scopeId: String, val level: String,
    val markupType: String, val markupValue: Long, val updatedAt: String
)
internal data class AdminCatalogPage<T>(val items: List<T>, val limit: Int, val offset: Int)
