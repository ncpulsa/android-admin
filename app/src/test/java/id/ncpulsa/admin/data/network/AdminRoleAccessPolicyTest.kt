package id.ncpulsa.admin.data.network

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminRoleAccessPolicyTest {
    @Test fun readRequestsDoNotTriggerRoleLookup() {
        assertFalse(AdminRoleAccessPolicy.requiresRoleCheck("GET"))
        assertFalse(AdminRoleAccessPolicy.requiresRoleCheck("HEAD"))
        assertTrue(AdminRoleAccessPolicy.requiresRoleCheck("POST"))
        assertTrue(AdminRoleAccessPolicy.requiresRoleCheck("PATCH"))
        assertTrue(AdminRoleAccessPolicy.requiresRoleCheck("DELETE"))
    }

    @Test fun allRolesCanRead() {
        listOf("Super Admin", "Admin Deposit", "Admin", "Support").forEach { role ->
            assertTrue(AdminRoleAccessPolicy.allows(role, "GET", "/api/users"))
            assertTrue(AdminRoleAccessPolicy.allows(role, "HEAD", "/api/users"))
        }
    }

    @Test fun superAdminCanMutateAnyEndpoint() {
        assertTrue(AdminRoleAccessPolicy.allows("Super Admin", "PATCH", "/api/users/abc"))
        assertTrue(AdminRoleAccessPolicy.allows("super admin", "DELETE", "/api/users/abc"))
    }

    @Test fun depositAdminCanOnlyDecideDepositsAmongMutations() {
        assertTrue(AdminRoleAccessPolicy.allows("Admin Deposit", "POST", "/api/deposits/dep_123/decision"))
        assertFalse(AdminRoleAccessPolicy.allows("Admin Deposit", "POST", "/api/deposits/dep_123/approve"))
        assertFalse(AdminRoleAccessPolicy.allows("Admin Deposit", "PATCH", "/api/deposits/dep_123/decision"))
        assertFalse(AdminRoleAccessPolicy.allows("Admin Deposit", "DELETE", "/api/users/abc"))
    }

    @Test fun everyAdminRoleCanReplyToLivechat() {
        listOf("Admin Deposit", "Admin", "Support", "Operator").forEach { role ->
            assertTrue(AdminRoleAccessPolicy.allows(role, "POST", "/api/support/tickets/ticket_123/reply"))
        }
    }

    @Test fun chatStateChangesAndDeletionAreRestricted() {
        listOf("Admin Deposit", "Admin", "Support").forEach { role ->
            assertFalse(AdminRoleAccessPolicy.allows(role, "POST", "/api/support/tickets/ticket_123/resolve"))
            assertFalse(AdminRoleAccessPolicy.allows(role, "POST", "/api/support/tickets/ticket_123/close"))
            assertFalse(AdminRoleAccessPolicy.allows(role, "DELETE", "/api/support/tickets/ticket_123"))
        }
    }

    @Test fun sessionMaintenanceIsAllowedForEveryRole() {
        listOf("Admin Deposit", "Admin", "Support").forEach { role ->
            assertTrue(AdminRoleAccessPolicy.allows(role, "POST", "/api/auth/logout"))
            assertTrue(AdminRoleAccessPolicy.allows(role, "POST", "/api/admin/push-token/"))
            assertTrue(AdminRoleAccessPolicy.allows(role, "DELETE", "/api/admin/push-token/"))
        }
    }

    @Test fun endpointPatternsRejectExtraSegmentsAndInvalidIds() {
        assertFalse(AdminRoleAccessPolicy.allows("Admin", "POST", "/api/support/tickets/a/reply/extra"))
        assertFalse(AdminRoleAccessPolicy.allows("Admin", "POST", "/api/support/tickets/a.b/reply"))
        assertFalse(AdminRoleAccessPolicy.allows("Admin Deposit", "POST", "/api/deposits/a.b/decision"))
    }

    @Test fun unknownRolesRemainReadOnlyExceptChatReply() {
        assertFalse(AdminRoleAccessPolicy.allows("Unknown", "PUT", "/api/settings"))
        assertTrue(AdminRoleAccessPolicy.allows("Unknown", "POST", "/api/support/tickets/ticket_1/reply"))
    }
}
