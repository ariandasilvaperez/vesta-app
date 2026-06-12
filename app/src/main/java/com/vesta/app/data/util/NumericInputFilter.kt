package com.vesta.app.data.util

/**
 * Filtra lo que el usuario teclea en campos numéricos/fecha
 * para que no meta letras raras ni más de un separador decimal.
 */
object NumericInputFilter {

    /** Dígitos y como mucho una coma o punto decimal */
    fun filterDecimal(raw: String): String {
        val out = StringBuilder()
        var hasSeparator = false
        for (c in raw) {
            when {
                c.isDigit() -> out.append(c)
                (c == '.' || c == ',') && !hasSeparator -> {
                    out.append(c)
                    hasSeparator = true
                }
            }
        }
        return out.toString()
    }

    // Solo enteros (p.ej. cuántas facturas recientes mostrar)
    fun filterInteger(raw: String, maxLength: Int = Int.MAX_VALUE): String =
        raw.filter { it.isDigit() }.take(maxLength)

    /* Fecha ISO mientras escribes: yyyy-MM-dd, max 10 chars */
    fun filterIsoDate(raw: String): String =
        raw.filter { it.isDigit() || it == '-' }.take(10)
}
