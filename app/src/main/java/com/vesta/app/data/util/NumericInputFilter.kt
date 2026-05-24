package com.vesta.app.data.util

/**
 * Strips characters that are not allowed while the user types in numeric fields.
 */
object NumericInputFilter {

    /** Digits plus at most one decimal separator (`,` or `.`). */
    fun filterDecimal(raw: String): String {
        val out = StringBuilder()
        var hasSeparator = false
        for (c in raw) {
            when {
                c.isDigit() -> out.append(c)
                (c == '.' || c == ',') && !hasSeparator -> {
                    out.append(c)
                    hasSeparator = true
                }
            }
        }
        return out.toString()
    }

    /** Whole numbers only (e.g. recent invoices count). */
    fun filterInteger(raw: String, maxLength: Int = Int.MAX_VALUE): String =
        raw.filter { it.isDigit() }.take(maxLength)

    /** ISO date while typing: digits and hyphens, max 10 chars (`yyyy-MM-dd`). */
    fun filterIsoDate(raw: String): String =
        raw.filter { it.isDigit() || it == '-' }.take(10)
}
