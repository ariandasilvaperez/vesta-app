package com.vesta.app.data.model

import androidx.annotation.StringRes
import com.vesta.app.R

enum class DisplayCurrency(@StringRes val labelResId: Int, val symbol: String) {
    EUR(R.string.currency_euro, "€"),
    USD(R.string.currency_dollar, "$");

    companion object {
        fun fromStored(raw: String?): DisplayCurrency =
            entries.find { it.name == raw?.trim() } ?: EUR
    }
}
