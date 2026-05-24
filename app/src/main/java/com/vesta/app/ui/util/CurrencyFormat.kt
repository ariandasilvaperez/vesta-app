package com.vesta.app.ui.util

import androidx.compose.runtime.compositionLocalOf
import com.vesta.app.data.model.DisplayCurrency
import com.vesta.app.data.util.CurrencyConverter
import java.util.Locale
import kotlin.math.roundToInt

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

    fun formatCompact(amountEur: Double): String =
        "${currency.symbol}${toDisplay(amountEur).roundToInt()}"

    fun formatSigned(amountEur: Double, isIncome: Boolean): String {
        val prefix = if (isIncome) "+" else "-"
        val body = format(amountEur).removePrefix(currency.symbol)
        return "$prefix${currency.symbol}$body"
    }

    fun formatChart(amountEur: Double): String =
        currency.symbol + String.format(Locale.US, "%.2f", toDisplay(amountEur))

    companion object {
        fun default(): CurrencyFormat = CurrencyFormat(DisplayCurrency.EUR)
    }
}

val LocalCurrencyFormat = compositionLocalOf { CurrencyFormat.default() }
