package id.ncpulsa.admin

import id.ncpulsa.admin.data.network.AdminIdentity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminPermissionPolicyTest {
    private fun identity(role: String, vararg permissions: String) =
        AdminIdentity("admin-1", "tester", "Tester", role, permissions.toSet())

    @Test
    fun superAdminCanOpenEveryKnownMenu() {
        val admin = identity("Super Admin")
        AdminMenuGroups.all.flatMap { it.items }.forEach { menu ->
            assertTrue("Expected Super Admin to open $menu", AdminPermissionPolicy.canOpen(admin, menu))
        }
    }

    @Test
    fun supportRoleGetsOnlyExplicitSupportPermission() {
        val admin = identity("Support", "support.manage")
        assertTrue(AdminPermissionPolicy.canOpen(admin, "Chat"))
        assertTrue(AdminPermissionPolicy.canOpen(admin, "Setelan Chat"))
        assertFalse(AdminPermissionPolicy.canOpen(admin, "Permintaan Hapus Akun"))
        assertFalse(AdminPermissionPolicy.canOpen(admin, "Manajemen Admin"))
        assertFalse(AdminPermissionPolicy.canOpen(admin, "Wallet"))
    }

    @Test
    fun permissionMappedMenusRequireTheirPermission() {
        val admin = identity("Admin", "users.manage", "reports.read")
        assertTrue(AdminPermissionPolicy.canOpen(admin, "Pengguna"))
        assertTrue(AdminPermissionPolicy.canOpen(admin, "Audit Log"))
        assertFalse(AdminPermissionPolicy.canOpen(admin, "Deposit"))
        assertFalse(AdminPermissionPolicy.canOpen(admin, "Provider"))
    }

    @Test
    fun privilegedSettingsRemainSuperAdminOnlyEvenWithOtherPermissions() {
        val admin = identity("Admin", "provider.manage", "deposits.manage", "reports.read")
        listOf(
            "Keamanan Identitas", "Email SMTP", "WhatsApp OTP", "WhatsApp CS",
            "Google Drive", "Manajemen Admin", "Permintaan Hapus Akun", "Akun Demo Play Store"
        ).forEach { menu -> assertFalse("$menu must remain Super Admin-only", AdminPermissionPolicy.canOpen(admin, menu)) }
    }

    @Test
    fun firstAllowedMenuUsesTheFirstGrantedMenu() {
        val admin = identity("Support", "support.manage", "reports.read")
        assertEquals("Chat", AdminPermissionPolicy.firstAllowedMenu(admin, listOf("Pengguna", "Chat", "Audit Log")))
    }

    @Test
    fun unknownRolesAndMenusDefaultToDenied() {
        val admin = identity("Unknown", "dashboard.read")
        assertFalse(AdminPermissionPolicy.canOpen(admin, "Manajemen Admin"))
        assertFalse(AdminPermissionPolicy.canOpen(admin, "Menu Tidak Dikenal"))
    }
}
