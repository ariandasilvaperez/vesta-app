package com.vesta.app.data.model

import androidx.annotation.StringRes
import com.vesta.app.R

// Moneda en la que ve el usuario los importes (en BD van en EUR)
enum class DisplayCurrency(@StringRes val labelResId: Int, val symbol: String) {
    EUR(R.string.currency_euro, "€"),
    USD(R.string.currency_dollar, "$");

    companion object {
        fun fromStored(raw: String?): DisplayCurrency =
            entries.find { it.name == raw?.trim() } ?: EUR // default EUR si no hay nada guardado
    }
}
