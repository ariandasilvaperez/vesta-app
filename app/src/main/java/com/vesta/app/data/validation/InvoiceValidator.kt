package com.vesta.app.data.validation

import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.model.InvoiceProductInput

// Reglas de negocio antes de guardar una factura/gasto
object InvoiceValidator {

    const val MAX_CLIENT_NAME_LENGTH = 200
    const val MAX_DESCRIPTION_LENGTH = 2000

    data class InvoiceInput(
        val clientName: String,
        val dueDate: String,
        val description: String?,
        val amount: Double,
        val products: List<InvoiceProductInput>
    )

    fun validate(input: InvoiceInput): ValidationResult {
        val clientName = input.clientName.trim()
        if (clientName.isBlank()) return ValidationResult.Invalid(ValidationError.CLIENT_NAME_BLANK)
        if (clientName.length > MAX_CLIENT_NAME_LENGTH) {
            return ValidationResult.Invalid(ValidationError.CLIENT_NAME_TOO_LONG)
        }
        if (input.dueDate.isNotBlank() && DateValidator.normalizeDueDate(input.dueDate) == null) {
            return ValidationResult.Invalid(ValidationError.DUE_DATE_INVALID)
        }
        val description = input.description?.trim()?.takeIf { it.isNotBlank() }
        if (description != null && description.length > MAX_DESCRIPTION_LENGTH) {
            return ValidationResult.Invalid(ValidationError.DESCRIPTION_TOO_LONG)
        }
        // Si hay productos, el importe sale de la suma de líneas; si no, del campo amount
        if (input.products.isNotEmpty()) {
            val sum = input.products.sumOf { it.quantity * it.unitPrice }
            if (sum <= 0) return ValidationResult.Invalid(ValidationError.AMOUNT_INVALID)
        } else if (input.amount <= 0) {
            return ValidationResult.Invalid(ValidationError.AMOUNT_INVALID)
        }
        return ValidationResult.Ok
    }

    /** Validación rápida de la entidad ya en BD (sin líneas de producto) */
    fun validateInvoiceEntity(invoice: Invoice): ValidationResult {
        return validate(
            InvoiceInput(
                clientName = invoice.clientName,
                dueDate = invoice.dueDate,
                description = invoice.description,
                amount = invoice.amount,
                products = emptyList()
            )
        )
    }

    fun validateProducts(products: List<InvoiceProductInput>): ValidationResult {
        for (p in products) {
            if (p.name.isBlank() || p.name.length > ProductValidator.MAX_NAME_LENGTH) {
                return ValidationResult.Invalid(ValidationError.PRODUCT_LINE_INVALID)
            }
            if (p.quantity <= 0 || p.unitPrice < 0) {
                return ValidationResult.Invalid(ValidationError.PRODUCT_LINE_INVALID)
            }
        }
        return ValidationResult.Ok
    }

    // Lo que usa el repo antes de insert/update: id válido + fecha resuelta + productos
    fun validateForSave(
        invoice: Invoice,
        products: List<InvoiceProductInput>
    ): ValidationResult {
        if (invoice.id < 0) return ValidationResult.Invalid(ValidationError.INVOICE_ID_INVALID)
        val productResult = validateProducts(products)
        if (productResult is ValidationResult.Invalid) return productResult
        val dueDate = DateValidator.resolveDueDate(invoice.dueDate)
            ?: return ValidationResult.Invalid(ValidationError.DUE_DATE_INVALID)
        val amount = if (products.isNotEmpty()) {
            products.sumOf { it.quantity * it.unitPrice }
        } else {
            invoice.amount
        }
        return validate(
            InvoiceInput(
                clientName = invoice.clientName,
                dueDate = dueDate,
                description = invoice.description,
                amount = amount,
                products = products
            )
        )
    }
}
