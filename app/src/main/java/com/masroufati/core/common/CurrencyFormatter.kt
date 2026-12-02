package com.masroufati.core.common

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Exact minor-unit monetary formatting and parsing (no floating-point drift).
 */
object CurrencyFormatter {

    private const val MINOR_FACTOR = 100L

    fun formatNumber(amountMinorUnits: Long): String {
        val isNegative = amountMinorUnits < 0L
        val absMinor = kotlin.math.abs(amountMinorUnits)
        val major = absMinor / MINOR_FACTOR
        val minor = absMinor % MINOR_FACTOR
        val symbols = DecimalFormatSymbols(Locale.US)
        val majorFormatted = DecimalFormat("#,##0", symbols).format(major)
        val minorFormatted = minor.toString().padStart(2, '0')
        val prefix = if (isNegative) "-" else ""
        return "$prefix$majorFormatted.$minorFormatted"
    }

    fun formatWithCurrency(
        amountMinorUnits: Long,
        currencyCode: String,
        isArabic: Boolean,
    ): String {
        val number = formatNumber(amountMinorUnits)
        val label = currencyDisplayLabel(currencyCode, isArabic)
        return "$number $label"
    }

    fun currencyDisplayLabel(currencyCode: String, isArabic: Boolean): String =
        when (currencyCode.uppercase(Locale.ROOT)) {
            "SAR" -> if (isArabic) "ر.س" else "SAR"
            "YER" -> if (isArabic) "ر.ي" else "YER"
            "USD" -> if (isArabic) "$" else "USD"
            "AED" -> if (isArabic) "د.إ" else "AED"
            "EGP" -> if (isArabic) "ج.م" else "EGP"
            else -> currencyCode.uppercase(Locale.ROOT)
        }

    /**
     * Parses user-entered decimal strings (supports Arabic-Indic digits and Arabic decimal separator)
     * into positive minor units, or returns null when invalid / <= 0.
     */
    fun parsePositiveMinorUnits(rawInput: String): Long? {
        val normalized = normalizeDigits(rawInput.trim())
            .replace(",", "")
            .replace("٫", ".")
            .replace(" ", "")
        if (normalized.isEmpty()) return null
        val decimal = normalized.toBigDecimalOrNull() ?: return null
        if (decimal <= BigDecimal.ZERO) return null
        return try {
            decimal
                .multiply(BigDecimal.valueOf(MINOR_FACTOR))
                .setScale(0, RoundingMode.HALF_UP)
                .longValueExact()
                .takeIf { it > 0L }
        } catch (_: ArithmeticException) {
            null
        }
    }

    fun minorUnitsToInputString(amountMinorUnits: Long): String {
        if (amountMinorUnits <= 0L) return ""
        val major = amountMinorUnits / MINOR_FACTOR
        val minor = amountMinorUnits % MINOR_FACTOR
        return if (minor == 0L) {
            major.toString()
        } else {
            "$major.${minor.toString().padStart(2, '0')}"
        }
    }

    private fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
                in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}
