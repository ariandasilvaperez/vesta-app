package com.vesta.app.data.validation

// Limpia el texto de búsqueda antes de pasarlo al LIKE de SQLite
object SearchSanitizer {

    private const val MAX_LENGTH = 100

    fun sanitize(raw: String): String {
        val trimmed = raw.trim().take(MAX_LENGTH)
        // tuve que escapar el % y _ porque petaba la búsqueda (LIKE los interpreta como comodines)
        return trimmed
            .replace("\\", "\\\\")
            .replace("%", "\\%")
            .replace("_", "\\_")
    }
}
