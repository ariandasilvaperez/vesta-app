package com.vesta.app.data.validation

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

// Fechas de vencimiento en ISO yyyy-MM-dd; si el usuario deja vacío, usamos hoy
object DateValidator {

    private val ISO_PATTERN = Regex("""^\d{4}-\d{2}-\d{2}$""")
    // STRICT para que no se cuelen cosas tipo 2024-02-30
    private val STRICT_FORMATTER = DateTimeFormatter.ofPattern("uuuu-MM-dd")
        .withResolverStyle(ResolverStyle.STRICT)

    fun normalizeDueDate(raw: String): String? {
        val trimmed = raw.trim().take(10)
        if (!ISO_PATTERN.matches(trimmed)) return null
        return try {
            LocalDate.parse(trimmed, STRICT_FORMATTER)
            trimmed
        } catch (_: DateTimeParseException) {
            null
        }
    }

    fun isValidDueDate(raw: String): Boolean = normalizeDueDate(raw) != null

    /** Si viene vacío → hoy (zona del móvil). Si no, tiene que ser ISO válido. */
    fun resolveDueDate(raw: String): String? {
        if (raw.trim().isEmpty()) {
            return LocalDate.now(ZoneId.systemDefault()).format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
        return normalizeDueDate(raw)
    }
}
