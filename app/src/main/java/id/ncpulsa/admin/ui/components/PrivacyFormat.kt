package id.ncpulsa.admin.ui.components

/** Mask personal contact data in list screens while retaining enough context to distinguish records. */
internal fun maskAdminEmail(value: String): String {
    val parts = value.trim().split("@", limit = 2)
    if (parts.size != 2 || parts[0].isBlank()) return "••••"
    return parts[0].take(1) + "•••@" + parts[1]
}

internal fun maskAdminPhone(value: String): String {
    val digits = value.filter(Char::isDigit)
    if (digits.length < 5) return "••••"
    return "••••••" + digits.takeLast(4)
}
