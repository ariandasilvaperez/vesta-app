package com.vesta.app.data.validation

object SearchSanitizer {

    private const val MAX_LENGTH = 100

    fun sanitize(raw: String): String {
        val trimmed = raw.trim().take(MAX_LENGTH)
        return trimmed
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
    }
}
