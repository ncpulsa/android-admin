package id.ncpulsa.admin.features.communication

/** Pure menu state machine; it has no WhatsApp transport, OTP, Android service, or network dependency. */
internal enum class BotProductCategory(val key: String, val label: String) {
    PULSA("pulsa", "Pulsa"), DATA("data", "Paket Data"), PLN("pln", "Token PLN"),
    EWALLET("ewallet", "E-Wallet"), GAME_VOUCHER("game", "Voucher Game")
}
internal data class BotProduct(val sku: String, val name: String, val displayPrice: String, val destinationLabel: String = "Nomor/ID tujuan")
internal data class BotOption(val key: String, val label: String)
internal interface BotCatalog {
    fun operators(category: BotProductCategory): List<String>
    fun products(category: BotProductCategory, operator: String?): List<BotProduct>
}
internal enum class BotStage { MAIN_MENU, OPERATOR, PRODUCT, DESTINATION, CONFIRMATION }
internal data class BotConversation(
    val stage: BotStage = BotStage.MAIN_MENU,
    val category: BotProductCategory? = null,
    val operator: String? = null,
    val product: BotProduct? = null,
    val destination: String? = null
)
internal sealed interface BotIntent {
    data class CreateTransaction(val category: BotProductCategory, val operator: String?, val product: BotProduct, val destination: String) : BotIntent
    data object CheckTransactions : BotIntent
    data object CheckBalance : BotIntent
}
internal data class BotReply(val conversation: BotConversation, val text: String, val options: List<BotOption> = emptyList(), val intent: BotIntent? = null)

/**
 * Catalog data must come from the current NcPulsa API. Returned intents are requests only:
 * server-side member auth, account status, product, price, balance and idempotency checks
 * are mandatory before a transaction can be created.
 */
internal class WhatsAppBotConversationEngine(private val catalog: BotCatalog) {
    private val mainOptions = listOf(
        BotOption("pulsa", "Pulsa"), BotOption("data", "Paket Data"),
        BotOption("pln", "Token PLN"), BotOption("ewallet", "E-Wallet"),
        BotOption("game", "Voucher Game"), BotOption("transactions", "Cek Transaksi"),
        BotOption("balance", "Cek Saldo")
    )

    fun start() = mainMenu(BotConversation())

    fun handle(current: BotConversation, rawInput: String): BotReply {
        val input = rawInput.trim()
        if (input.isEmpty()) return promptAgain(current)
        when (input.lowercase()) {
            "menu", "menu utama", "0" -> return mainMenu(BotConversation())
            "batal", "cancel" -> return mainMenu(BotConversation(), "Pesanan dibatalkan.\n")
            "kembali", "back" -> return goBack(current)
        }
        return when (current.stage) {
            BotStage.MAIN_MENU -> handleMain(input)
            BotStage.OPERATOR -> handleOperator(current, input)
            BotStage.PRODUCT -> handleProduct(current, input)
            BotStage.DESTINATION -> handleDestination(current, input)
            BotStage.CONFIRMATION -> handleConfirmation(current, input)
        }
    }

    private fun handleMain(input: String): BotReply {
        val selected = select(mainOptions, input) ?: return mainMenu(BotConversation(), "Pilihan tidak dikenali. ")
        if (selected.key == "transactions") return BotReply(BotConversation(), "Permintaan cek transaksi menunggu validasi akun.", intent = BotIntent.CheckTransactions)
        if (selected.key == "balance") return BotReply(BotConversation(), "Permintaan cek saldo menunggu validasi akun.", intent = BotIntent.CheckBalance)
        val category = BotProductCategory.values().first { it.key == selected.key }
        val operators = catalog.operators(category).distinct().filter(String::isNotBlank)
        if (operators.isNotEmpty()) return BotReply(
            BotConversation(stage = BotStage.OPERATOR, category = category),
            "Pilih operator " + category.label + ":",
            operators.mapIndexed { index, name -> BotOption((index + 1).toString(), name) }
        )
        return showProducts(BotConversation(category = category), category, null)
    }

    private fun handleOperator(current: BotConversation, input: String): BotReply {
        val category = current.category ?: return mainMenu(BotConversation())
        val operators = catalog.operators(category).distinct().filter(String::isNotBlank)
        val options = operators.mapIndexed { i, name -> BotOption((i + 1).toString(), name) }
        val selected = select(options, input) ?: return BotReply(current, "Operator tidak dikenali. Pilih kembali:", options)
        return showProducts(current.copy(operator = selected.label), category, selected.label)
    }

    private fun showProducts(current: BotConversation, category: BotProductCategory, operator: String?): BotReply {
        val products = availableProducts(category, operator)
        if (products.isEmpty()) return mainMenu(BotConversation(), "Produk belum tersedia untuk pilihan ini.\n")
        return BotReply(current.copy(stage = BotStage.PRODUCT), "Pilih produk:",
            products.mapIndexed { i, p -> BotOption((i + 1).toString(), p.name + " — " + p.displayPrice) })
    }

    private fun handleProduct(current: BotConversation, input: String): BotReply {
        val category = current.category ?: return mainMenu(BotConversation())
        val products = availableProducts(category, current.operator)
        val options = products.mapIndexed { i, p -> BotOption((i + 1).toString(), p.name) }
        val selected = select(options, input) ?: return promptAgain(current)
        val product = products.getOrNull((selected.key.toIntOrNull() ?: 0) - 1) ?: return promptAgain(current)
        return BotReply(current.copy(stage = BotStage.DESTINATION, product = product),
            "Masukkan " + product.destinationLabel + ". Ketik Kembali atau Batal kapan saja.")
    }

    private fun handleDestination(current: BotConversation, input: String): BotReply {
        val destination = input.filterNot(Char::isWhitespace)
        if (destination.length !in 4..32 || destination.any { !(it.isLetterOrDigit() || it in "-_.") }) {
            return BotReply(current, "Tujuan tidak valid. Masukkan 4–32 karakter huruf/angka.")
        }
        val product = current.product ?: return mainMenu(BotConversation())
        return BotReply(current.copy(stage = BotStage.CONFIRMATION, destination = destination),
            "Periksa pesanan:\nProduk: " + product.name + "\nHarga: " + product.displayPrice +
                "\nTujuan: " + destination + "\n\nKetik 1 untuk Konfirmasi atau 2 untuk Batal.",
            listOf(BotOption("1", "Konfirmasi"), BotOption("2", "Batal")))
    }

    private fun handleConfirmation(current: BotConversation, input: String): BotReply {
        if (input == "2") return mainMenu(BotConversation(), "Pesanan dibatalkan.\n")
        if (input != "1") return promptAgain(current)
        val category = current.category ?: return mainMenu(BotConversation())
        val product = current.product ?: return mainMenu(BotConversation())
        val destination = current.destination ?: return mainMenu(BotConversation())
        return BotReply(BotConversation(),
            "Permintaan diteruskan untuk pemeriksaan server. Transaksi belum berhasil sebelum server mengonfirmasi.",
            intent = BotIntent.CreateTransaction(category, current.operator, product, destination))
    }

    private fun goBack(current: BotConversation): BotReply {
        return when (current.stage) {
        BotStage.MAIN_MENU, BotStage.OPERATOR -> mainMenu(BotConversation())
        BotStage.PRODUCT -> {
            val category = current.category ?: return mainMenu(BotConversation())
            val operators = catalog.operators(category).distinct().filter(String::isNotBlank)
            if (operators.isEmpty()) mainMenu(BotConversation()) else BotReply(
                current.copy(stage = BotStage.OPERATOR, operator = null, product = null, destination = null),
                "Pilih operator:", operators.mapIndexed { i, name -> BotOption((i + 1).toString(), name) })
        }
        BotStage.DESTINATION -> {
            val category = current.category ?: return mainMenu(BotConversation())
            showProducts(current.copy(product = null, destination = null), category, current.operator)
        }
        BotStage.CONFIRMATION -> BotReply(current.copy(stage = BotStage.DESTINATION, destination = null), "Masukkan kembali tujuan transaksi.")
        }
    }

    private fun promptAgain(current: BotConversation): BotReply {
        return when (current.stage) {
        BotStage.MAIN_MENU -> mainMenu(current, "Pilihan tidak valid. ")
        BotStage.OPERATOR -> {
            val category = current.category ?: return mainMenu(BotConversation())
            val names = catalog.operators(category).distinct().filter(String::isNotBlank)
            BotReply(current, "Pilih nomor operator yang tersedia:", names.mapIndexed { i, name -> BotOption((i + 1).toString(), name) })
        }
        BotStage.PRODUCT -> {
            val products = current.category?.let { availableProducts(it, current.operator) }.orEmpty()
            BotReply(current, "Pilih nomor produk yang tersedia:", products.mapIndexed { i, p -> BotOption((i + 1).toString(), p.name + " — " + p.displayPrice) })
        }
        BotStage.DESTINATION -> BotReply(current, "Tujuan belum valid. Masukkan kembali nomor/ID tujuan.")
        BotStage.CONFIRMATION -> BotReply(current, "Ketik 1 untuk Konfirmasi atau 2 untuk Batal.", listOf(BotOption("1", "Konfirmasi"), BotOption("2", "Batal")))
        }
    }

    private fun availableProducts(category: BotProductCategory, operator: String?) =
        catalog.products(category, operator).filter { it.sku.isNotBlank() && it.name.isNotBlank() && it.displayPrice.isNotBlank() }

    private fun select(options: List<BotOption>, input: String): BotOption? =
        options.firstOrNull { it.key.equals(input, ignoreCase = true) }
            ?: input.toIntOrNull()?.let { options.getOrNull(it - 1) }

    private fun mainMenu(conversation: BotConversation, prefix: String = "") =
        BotReply(conversation, prefix + "Menu utama NcPulsa:", mainOptions)
}
