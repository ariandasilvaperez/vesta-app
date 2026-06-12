package com.vesta.app.ui.util

import androidx.compose.runtime.compositionLocalOf
import com.vesta.app.data.model.DisplayCurrency
import com.vesta.app.data.util.CurrencyConverter
import java.util.Locale
import kotlin.math.roundToInt

// Formatea importes: en BD van en EUR; aquí convertimos y mostramos € o $ según Ajustes.

data class CurrencyFormat(val currency: DisplayCurrency) {

    val symbol: String get() = currency.symbol

    fun toDisplay(amountEur: Double): Double = CurrencyConverter.toDisplay(amountEur, currency)

    fun toCanonical(displayAmount: Double): Double =
        CurrencyConverter.toCanonical(displayAmount, currency)

    fun format(amountEur: Double): String {
        val display = toDisplay(amountEur)
        return if (display % 1.0 == 0.0) {
            "${currency.symbol}${display.toLong()}"
        } else {
            currency.symbol + String.format(Locale.US, "%.2f", display)
        }
    }

    // Dashboard: sin decimales para que quepa en la barra de presupuesto.
    fun formatCompact(amountEur: Double): String =
        "${currency.symbol}${toDisplay(amountEur).roundToInt()}"

    // Gráfico: siempre dos decimales encima de cada barra.
    fun formatChart(amountEur: Double): String =
        currency.symbol + String.format(Locale.US, "%.2f", toDisplay(amountEur))

    companion object {
        fun default(): CurrencyFormat = CurrencyFormat(DisplayCurrency.EUR)
    }
}

// CompositionLocal: cualquier Composable hijo lee la moneda sin pasar parámetros.
val LocalCurrencyFormat = compositionLocalOf { CurrencyFormat.default() }
