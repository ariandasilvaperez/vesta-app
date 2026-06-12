package com.vesta.app.data.model

import androidx.annotation.StringRes
import com.vesta.app.R

enum class AppLanguage(val tag: String, @StringRes val labelResId: Int) {
    EN("en", R.string.language_english),
    ES("es", R.string.language_spanish);

    companion object {
        // Lee de settings; si viene basura o null → inglés
        fun fromStored(raw: String?): AppLanguage =
            entries.find { it.name == raw?.trim() } ?: EN
    }
}
