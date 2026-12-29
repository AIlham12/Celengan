package com.celengan.app.core.format

import java.text.NumberFormat
import java.util.Locale

private val IndonesiaLocale: Locale = Locale.forLanguageTag("id-ID")

/** Format nominal Long menjadi format Indonesia tanpa desimal, contoh: Rp1.000.000 */
fun formatRupiah(amount: Long, showSign: Boolean = false): String {
    val absolute = if (amount < 0) -amount else amount
    val formatted = NumberFormat.getIntegerInstance(IndonesiaLocale).format(absolute)
    val prefix = when {
        amount < 0 -> "-Rp"
        showSign && amount > 0 -> "+Rp"
        else -> "Rp"
    }
    return "$prefix$formatted"
}
