package id.ncpulsa.admin.data.reports

internal data class ReportRow(val status: String, val count: Int, val amount: Long, val profit: Long = 0)
internal data class ReportUserLevel(val level: String, val count: Int)
internal data class ReportBestSeller(val name: String, val sold: Int, val revenue: Long)
internal data class AdminReportData(
    val from: String, val to: String, val transactions: List<ReportRow>,
    val deposits: List<ReportRow>, val commissions: List<ReportRow>,
    val users: List<ReportUserLevel>, val bestSellers: List<ReportBestSeller>
)
