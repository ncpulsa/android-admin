package id.ncpulsa.admin.notifications

import org.junit.Assert.assertEquals
import org.junit.Test

class AdminNotificationChannelsTest {
    @Test
    fun mapsDepositEventsToDepositChannel() {
        listOf("deposit_pending", "deposit.created", "deposit.approved", "deposit.rejected")
            .forEach { event ->
                assertEquals("ncpulsa_deposits", AdminNotificationChannels.channelFor(event))
            }
    }

    @Test
    fun mapsSupportEventsToChatChannel() {
        listOf("support_new_ticket", "support_new_message")
            .forEach { event ->
                assertEquals("ncpulsa_chats", AdminNotificationChannels.channelFor(event))
            }
    }

    @Test
    fun mapsIdentityAndSecurityEventsToDedicatedChannels() {
        assertEquals(
            "ncpulsa_verifications",
            AdminNotificationChannels.channelFor("identity_verification_pending")
        )
        assertEquals(
            "ncpulsa_security",
            AdminNotificationChannels.channelFor("admin_login_rate_limited")
        )
        assertEquals(
            "ncpulsa_security",
            AdminNotificationChannels.channelFor("login_alert")
        )
    }

    @Test
    fun unknownAndMissingEventsUseGeneralChannel() {
        assertEquals("ncpulsa_general", AdminNotificationChannels.channelFor("unrecognized"))
        assertEquals("ncpulsa_general", AdminNotificationChannels.channelFor(null))
    }
}
