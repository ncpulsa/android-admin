package id.ncpulsa.admin.features.communication

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WhatsAppBotConversationEngineTest {
    private val product = BotProduct("TSEL10", "Telkomsel 10.000", "Rp10.500")
    private val catalog = object : BotCatalog {
        override fun operators(category: BotProductCategory): List<String> =
            if (category == BotProductCategory.PULSA) listOf("Telkomsel", "by.U", "XL", "AXIS", "Indosat", "Tri", "Smartfren") else emptyList()

        override fun products(category: BotProductCategory, operator: String?): List<BotProduct> =
            if (category == BotProductCategory.PULSA && operator == "Telkomsel") listOf(product) else emptyList()
    }
    private val engine = WhatsAppBotConversationEngine(catalog)

    @Test fun mainMenuContainsAllRequestedDestinations() {
        val reply = engine.start()
        assertEquals(7, reply.options.size)
        assertEquals("Pulsa", reply.options[0].label)
        assertEquals("Paket Data", reply.options[1].label)
        assertEquals("Cek Saldo", reply.options.last().label)
    }

    @Test fun pulsaFlowProducesOnlyARequestIntentAfterConfirmation() {
        var reply = engine.start()
        reply = engine.handle(reply.conversation, "1")
        assertEquals(BotStage.OPERATOR, reply.conversation.stage)
        assertEquals(7, reply.options.size)

        reply = engine.handle(reply.conversation, "1")
        assertEquals(BotStage.PRODUCT, reply.conversation.stage)
        assertTrue(reply.options.single().label.contains("Telkomsel 10.000"))

        reply = engine.handle(reply.conversation, "1")
        assertEquals(BotStage.DESTINATION, reply.conversation.stage)
        reply = engine.handle(reply.conversation, "081234567890")
        assertEquals(BotStage.CONFIRMATION, reply.conversation.stage)
        assertTrue(reply.text.contains("Rp10.500"))

        reply = engine.handle(reply.conversation, "1")
        val intent = reply.intent as BotIntent.CreateTransaction
        assertEquals("TSEL10", intent.product.sku)
        assertEquals("081234567890", intent.destination)
        assertEquals("Telkomsel", intent.operator)
        assertEquals(BotStage.MAIN_MENU, reply.conversation.stage)
    }

    @Test fun invalidDestinationDoesNotAdvanceConversation() {
        var reply = engine.handle(engine.start().conversation, "1")
        reply = engine.handle(reply.conversation, "1")
        reply = engine.handle(reply.conversation, "1")
        val invalid = engine.handle(reply.conversation, "12")
        assertEquals(BotStage.DESTINATION, invalid.conversation.stage)
        assertTrue(invalid.intent == null)
    }

    @Test fun cancelAndMainMenuResetConversation() {
        var reply = engine.handle(engine.start().conversation, "1")
        reply = engine.handle(reply.conversation, "batal")
        assertEquals(BotStage.MAIN_MENU, reply.conversation.stage)
        reply = engine.handle(engine.start().conversation, "1")
        reply = engine.handle(reply.conversation, "menu")
        assertEquals(BotStage.MAIN_MENU, reply.conversation.stage)
        assertFalse(reply.options.isEmpty())
    }

    @Test fun checkBalanceAndTransactionsReturnReadOnlyIntents() {
        val start = engine.start()
        assertTrue(engine.handle(start.conversation, "7").intent is BotIntent.CheckBalance)
        assertTrue(engine.handle(start.conversation, "6").intent is BotIntent.CheckTransactions)
    }
}
