package id.ncpulsa.admin.data.dashboard

/** Read-only dashboard payload returned by GET /api/dashboard. */
internal data class AdminDashboardData(
    val totalUsers: Long,
    val activeUsers: Long,
    val agents: Long,
    val resellers: Long,
    val products: Long,
    val transactionsToday: Long,
    val successfulToday: Long,
    val pendingToday: Long,
    val failedToday: Long,
    val depositsPending: Long,
    val totalWalletBalance: Long,
    val totalDeposits: Long,
    val totalCommissions: Long,
    val revenueToday: Long,
    val profitToday: Long,
    val recentActivity: List<AdminDashboardActivity>
)

internal data class AdminDashboardActivity(
    val id: String,
    val action: String,
    val adminName: String,
    val createdAt: String
)
