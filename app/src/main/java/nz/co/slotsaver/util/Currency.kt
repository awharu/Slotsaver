package nz.co.slotsaver.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

/**
 * Centralised currency formatting. All amounts in the app are stored as
 * cents (Int) to avoid floating-point drift; the UI converts to NZD
 * at the edge via [formatNzd].
 */
object Currency {

    private val nzLocale: Locale = Locale("en", "NZ")
    private val formatter: NumberFormat = NumberFormat.getCurrencyInstance(nzLocale).apply {
        currency = Currency.getInstance("NZD")
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }

    /** Format cents as NZD: 1234 → "$12.34" */
    fun formatNzd(cents: Int): String = formatter.format(cents / 100.0)

    /** Format cents without the dollar sign: 1234 → "12.34" */
    fun formatNzdNoSymbol(cents: Int): String {
        val whole = cents / 100
        val frac = (cents % 100).toString().padStart(2, '0')
        return "$whole.$frac"
    }

    /** Parse "12.34" or "$12.34" → 1234 cents. Returns null if invalid. */
    fun parseNzdToCents(input: String): Int? {
        val cleaned = input.trim().removePrefix("$").replace(",", "")
        val value = cleaned.toDoubleOrNull() ?: return null
        return (value * 100).toInt()
    }

    /** Compact format for tight UI: 12345 → "$123", 1234567 → "$12.3K" */
    fun formatNzdCompact(cents: Int): String {
        val whole = cents / 100
        return when {
            whole < 1_000 -> "$$whole"
            whole < 1_000_000 -> "$${whole / 1_000}.${(whole % 1_000) / 100}K"
            else -> "$${whole / 1_000_000}.${(whole % 1_000_000) / 100_000}M"
        }
    }
}
