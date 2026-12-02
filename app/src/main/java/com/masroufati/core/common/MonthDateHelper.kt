package com.masroufati.core.common

import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

data class EpochDayRange(
    val startEpochDay: Long,
    val endEpochDayInclusive: Long,
)

object MonthDateHelper {

    fun currentYearMonth(): YearMonth = YearMonth.now()

    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun monthRange(yearMonth: YearMonth): EpochDayRange =
        EpochDayRange(
            startEpochDay = yearMonth.atDay(1).toEpochDay(),
            endEpochDayInclusive = yearMonth.atEndOfMonth().toEpochDay(),
        )

    fun formatMonthLabel(yearMonth: YearMonth, isArabic: Boolean): String {
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        val formatter = DateTimeFormatter.ofPattern("MMMM yyyy", locale)
        return yearMonth.format(formatter)
    }

    fun formatShortDay(epochDay: Long, isArabic: Boolean): String {
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        val formatter = DateTimeFormatter.ofPattern("d MMM", locale)
        return LocalDate.ofEpochDay(epochDay).format(formatter)
    }
}
