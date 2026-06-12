package com.vesta.app.data.util

import com.vesta.app.data.model.DisplayCurrency
import java.util.Locale

/**
 * Conversión EUR ↔ moneda de visualización.
 * Guardamos en EUR siempre en BD; aquí convertimos al mostrar o al guardar lo que escribe el user.
 */
object CurrencyConverter {

    // Tasa fija offline (no hay API de cambio en el proyecto)
    const val EUR_TO_USD = 1.09

    fun toDisplay(amountEur: Double, currency: DisplayCurrency): Double = when (currency) {
        DisplayCurrency.EUR -> amountEur
        DisplayCurrency.USD -> amountEur * EUR_TO_USD
    }

    fun toCanonical(displayAmount: Double, currency: DisplayCurrency): Double = when (currency) {
        DisplayCurrency.EUR -> displayAmount
        DisplayCurrency.USD -> displayAmount / EUR_TO_USD
    }

    // Para rellenar inputs: si es entero no ponemos decimales feos
    fun formatForInput(value: Double): String {
        if (value % 1.0 == 0.0) return value.toLong().toString()
        return String.format(Locale.US, "%.2f", value)
    }
}
