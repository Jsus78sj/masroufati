package com.masroufati.core.common

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class CurrencyFormatterTest {

    @Test
    fun formatNumber_handlesExactMinorUnitsWithoutRoundingDrift() {
        assertThat(CurrencyFormatter.formatNumber(0L)).isEqualTo("0.00")
        assertThat(CurrencyFormatter.formatNumber(4550L)).isEqualTo("45.50")
        assertThat(CurrencyFormatter.formatNumber(125005L)).isEqualTo("1,250.05")
    }

    @Test
    fun formatWithCurrency_usesArabicAndEnglishLabels() {
        assertThat(CurrencyFormatter.formatWithCurrency(12000L, "SAR", isArabic = true))
            .isEqualTo("120.00 ر.س")
        assertThat(CurrencyFormatter.formatWithCurrency(12000L, "SAR", isArabic = false))
            .isEqualTo("120.00 SAR")
        assertThat(CurrencyFormatter.formatWithCurrency(50000L, "YER", isArabic = true))
            .isEqualTo("500.00 ر.ي")
    }

    @Test
    fun parsePositiveMinorUnits_parsesWesternAndArabicDigits() {
        assertThat(CurrencyFormatter.parsePositiveMinorUnits("45.5")).isEqualTo(4550L)
        assertThat(CurrencyFormatter.parsePositiveMinorUnits("٤٥٫٧٥")).isEqualTo(4575L)
        assertThat(CurrencyFormatter.parsePositiveMinorUnits("1,200")).isEqualTo(120000L)
    }

    @Test
    fun parsePositiveMinorUnits_rejectsZeroNegativeAndBlank() {
        assertThat(CurrencyFormatter.parsePositiveMinorUnits("")).isNull()
        assertThat(CurrencyFormatter.parsePositiveMinorUnits("0")).isNull()
        assertThat(CurrencyFormatter.parsePositiveMinorUnits("-10.5")).isNull()
        assertThat(CurrencyFormatter.parsePositiveMinorUnits("abc")).isNull()
    }
}
