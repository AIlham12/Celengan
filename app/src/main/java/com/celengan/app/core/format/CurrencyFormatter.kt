package com.celengan.app.core.format

import java.text.NumberFormat
import java.util.Locale

private val IndonesiaLocale: Locale = Locale.forLanguageTag("id-ID")
private val IntegerFormatter: ThreadLocal<NumberFormat> =
    object : ThreadLocal<NumberFormat>() {
        override fun initialValue(): NumberFormat =
            NumberFormat.getIntegerInstance(IndonesiaLocale)
    }

/** Format nominal Long menjadi format Indonesia tanpa desimal, contoh: Rp1.000.000 */
fun formatRupiah(amount: Long, showSign: Boolean = false): String {
    val absolute = if (amount < 0) -amount else amount
    val formatted = IntegerFormatter.get()!!.format(absolute)
    val prefix = when {
        amount < 0 -> "-Rp"
        showSign && amount > 0 -> "+Rp"
        else -> "Rp"
    }
    return "$prefix$formatted"
}

/**
 * Format ringkas tanpa "Rp" untuk sel kalender yang sempit.
 * Contoh: 500 -> "500", 25000 -> "25rb", 1250000 -> "1,25jt", 8500000 -> "8,5jt"
 */
fun formatCompactRupiah(amount: Long): String {
    val abs = if (amount < 0) -amount else amount
    return when {
        abs >= 1_000_000_000L -> formatScaled(abs, 1_000_000_000L, "M")
        abs >= 1_000_000L -> formatScaled(abs, 1_000_000L, "jt")
        abs >= 1_000L -> formatScaled(abs, 1_000L, "rb")
        else -> abs.toString()
    }
}

private fun formatScaled(value: Long, divisor: Long, suffix: String): String {
    val whole = value / divisor
    val remainder = value % divisor
    if (remainder == 0L) return "$whole$suffix"
    val decimal = ((remainder * 10L) / divisor).toInt()
    if (decimal == 0) {
        val twoDecimals = ((remainder * 100L) / divisor).toInt()
        return if (twoDecimals == 0) "$whole$suffix" else "$whole,${"%02d".format(twoDecimals)}$suffix"
    }
    return "$whole,$decimal$suffix"
}
