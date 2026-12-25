package id.ncpulsa.admin.data.network

/**
 * Client-side role gate for authenticated admin API mutations.
 * Server authorization remains authoritative; this prevents accidental UI/API writes.
 */
internal object AdminRoleAccessPolicy {
    /**
     * Read requests must never resolve the current role through the API client:
     * currentAdmin() itself performs an authenticated GET /api/auth/me.
     */
    fun requiresRoleCheck(method: String): Boolean =
        method.uppercase() != "GET" && method.uppercase() != "HEAD"

    fun allows(role: String, method: String, path: String): Boolean {
        val normalizedMethod = method.uppercase()
        if (!requiresRoleCheck(normalizedMethod)) return true

        val sessionMaintenance =
            (path == "/api/auth/logout" && normalizedMethod == "POST") ||
                (path == "/api/admin/push-token/" &&
                    (normalizedMethod == "POST" || normalizedMethod == "DELETE"))
        if (sessionMaintenance) return true

        if (role.equals("Super Admin", ignoreCase = true)) return true

        val depositDecision = normalizedMethod == "POST" &&
            Regex("^/api/deposits/[A-Za-z0-9_-]{1,128}/decision$").matches(path)
        if (role.equals("Admin Deposit", ignoreCase = true) && depositDecision) return true

        // All admin roles may reply; changing ticket state/deleting remains Super Admin-only.
        return normalizedMethod == "POST" &&
            Regex("^/api/support/tickets/[A-Za-z0-9_-]{1,128}/reply$").matches(path)
    }
}
