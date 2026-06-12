package com.vesta.app.data.model

/**
 * Línea de producto al crear/editar factura.
 * Todavía no tiene id de Room (eso se genera al insertar).
 */
data class InvoiceProductInput(
    val name: String,
    val quantity: Double,
    val unitPrice: Double,
    val sortOrder: Int = 0
)
