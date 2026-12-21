package id.ncpulsa.admin

import id.ncpulsa.admin.data.network.AdminIdentity
import id.ncpulsa.admin.ui.components.maskAdminEmail
import id.ncpulsa.admin.ui.components.maskAdminPhone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrivacyAndPermissionPolicyTest {
    @Test
    fun masksEmailAndKeepsDomainContext() {
        assertEquals("r•••@example.com", maskAdminEmail("rizki@example.com"))
        assertEquals("••••", maskAdminEmail("not-an-email"))
    }

    @Test
    fun masksPhoneAndKeepsOnlyLastFourDigits() {
        assertEquals("••••••7890", maskAdminPhone("+62 812-3456-7890"))
        assertEquals("••••", maskAdminPhone("1234"))
    }

    @Test
    fun regularAdminNeedsMappedPermission() {
        val admin = AdminIdentity(
            id = "1",
            username = "operator",
            displayName = "Operator",
            role = "Admin",
            permissions = setOf("users.manage")
        )

        assertTrue(AdminPermissionPolicy.canOpen(admin, "Pengguna"))
        assertFalse(AdminPermissionPolicy.canOpen(admin, "Wallet"))
        assertFalse(AdminPermissionPolicy.canOpen(admin, "Menu tidak dikenal"))
        assertFalse(AdminPermissionPolicy.canOpen(admin, "Google Drive"))
    }

    @Test
    fun accountWithoutAnyMenuPermissionHasNoFallbackMenu() {
        val admin = AdminIdentity(
            id = "2",
            username = "limited",
            displayName = "Limited",
            role = "Admin",
            permissions = emptySet()
        )

        assertEquals(null, AdminPermissionPolicy.firstAllowedMenu(admin, listOf("Ringkasan", "Pengguna")))
    }

    @Test
    fun accountFallsBackOnlyToAnAuthorizedMenu() {
        val admin = AdminIdentity(
            id = "3",
            username = "operator",
            displayName = "Operator",
            role = "Admin",
            permissions = setOf("users.manage")
        )

        assertEquals("Pengguna", AdminPermissionPolicy.firstAllowedMenu(admin, listOf("Ringkasan", "Pengguna")))
    }

    @Test
    fun superAdminCanOpenAllDeclaredMenus() {
        val admin = AdminIdentity(
            id = "1",
            username = "root",
            displayName = "Root",
            role = "Super Admin"
        )

        assertTrue(AdminPermissionPolicy.canOpen(admin, "Google Drive"))
        assertTrue(AdminPermissionPolicy.canOpen(admin, "Menu tidak dikenal"))
    }
}
