package com.vesta.app.data.validation

import com.vesta.app.data.model.InvoiceProductInput

// Parseo y validación de líneas de producto en el formulario de factura
object ProductValidator {

    const val MAX_NAME_LENGTH = 200

    data class ProductLineInput(
        val name: String,
        val quantityRaw: String,
        val unitPriceRaw: String
    )

    /**
     * Convierte las filas del formulario a InvoiceProductInput.
     * null = fila con nombre pero cantidad/precio mal (solo si forSave).
     * Si forSave es false, las filas a medias se ignoran en vez de petar.
     */
    fun parseProductInputs(
        lines: List<ProductLineInput>,
        forSave: Boolean
    ): List<InvoiceProductInput>? {
        val out = mutableListOf<InvoiceProductInput>()
        for (line in lines) {
            if (line.name.isBlank()) continue // fila vacía, la saltamos
            if (line.name.trim().length > MAX_NAME_LENGTH) {
                if (forSave) return null else continue
            }
            val q = parseDecimal(line.quantityRaw)
            if (q == null) {
                if (forSave) return null else continue
            }
            val p = parseDecimal(line.unitPriceRaw)
            if (p == null) {
                if (forSave) return null else continue
            }
            if (q <= 0 || p < 0) {
                if (forSave) return null else continue
            }
            out.add(InvoiceProductInput(line.name.trim(), q, p, out.size))
        }
        return out
    }

    fun parseDecimal(raw: String): Double? =
        raw.replace(",", ".").replace(" ", "").trim().toDoubleOrNull()
}
