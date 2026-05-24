package com.vesta.app.data.model

enum class DisplayCurrency(val label: String, val symbol: String) {
    EUR("Euro", "€"),
    USD("Dólar", "$");

    companion object {
        fun fromStored(raw: String?): DisplayCurrency =
            entries.find { it.name == raw?.trim() } ?: EUR
    }
}
