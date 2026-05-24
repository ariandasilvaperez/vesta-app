package com.vesta.app.data.model

/**
 * Product line when creating or updating an invoice (no DB id yet).
 */
data class InvoiceProductInput(
    val name: String,
    val quantity: Double,
    val unitPrice: Double,
    val sortOrder: Int = 0
)
