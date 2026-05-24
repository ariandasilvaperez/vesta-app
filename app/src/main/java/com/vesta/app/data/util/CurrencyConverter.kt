package com.vesta.app.data.util

import com.vesta.app.data.model.DisplayCurrency
import java.util.Locale

/**
 * Amounts are stored canonically in EUR. Display currency converts at UI and input boundaries.
 */
object CurrencyConverter {

    /** Fixed offline rate: 1 EUR = [EUR_TO_USD] USD. */
    const val EUR_TO_USD = 1.09

    fun toDisplay(amountEur: Double, currency: DisplayCurrency): Double = when (currency) {
        DisplayCurrency.EUR -> amountEur
        DisplayCurrency.USD -> amountEur * EUR_TO_USD
    }

    fun toCanonical(displayAmount: Double, currency: DisplayCurrency): Double = when (currency) {
        DisplayCurrency.EUR -> displayAmount
        DisplayCurrency.USD -> displayAmount / EUR_TO_USD
    }

    fun formatForInput(value: Double): String {
        if (value % 1.0 == 0.0) return value.toLong().toString()
        return String.format(Locale.US, "%.2f", value)
    }
}
