package com.celengan.app.core.format

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val IdLocale: Locale = Locale.forLanguageTag("id-ID")
private val ShortDateFormatter = DateTimeFormatter.ofPattern("d MMM", IdLocale)
private val FullDateFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", IdLocale)
private val HeaderDateFormatter = DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", IdLocale)
private val MonthNameFormatter = DateTimeFormatter.ofPattern("MMMM", IdLocale)
private val MonthYearFormatter = DateTimeFormatter.ofPattern("MMMM yyyy", IdLocale)

fun LocalDate.toYearMonthKey(): String = YearMonth.from(this).toString()

fun YearMonth.formatMonthName(): String = format(MonthNameFormatter)

fun YearMonth.formatMonthYear(): String = format(MonthYearFormatter)

fun LocalDate.formatHeaderDate(): String = format(HeaderDateFormatter)

fun LocalDate.formatFullDate(): String = format(FullDateFormatter)

/** Tanggal natural Indonesia: Hari ini, Kemarin, 28 Des, atau 28 Des 2025. */
fun formatRelativeDate(epochDay: Long, today: LocalDate = LocalDate.now()): String {
    val date = LocalDate.ofEpochDay(epochDay)
    return when {
        date == today -> "Hari ini"
        date == today.minusDays(1) -> "Kemarin"
        date.year == today.year -> date.format(ShortDateFormatter)
        else -> date.format(FullDateFormatter)
    }
}
