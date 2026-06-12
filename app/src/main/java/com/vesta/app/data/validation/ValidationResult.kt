package com.vesta.app.data.validation

// Códigos de error que luego el ViewModel traduce a strings
enum class ValidationError {
    CLIENT_NAME_BLANK,
    CLIENT_NAME_TOO_LONG,
    DUE_DATE_INVALID,
    DESCRIPTION_TOO_LONG,
    AMOUNT_INVALID,
    PRODUCT_LINE_INVALID,
    MONTHLY_GOAL_INVALID,
    RECENT_COUNT_INVALID,
    INVOICE_ID_INVALID
}

/** Resultado de validar un formulario: Ok o Invalid con el motivo concreto */
sealed class ValidationResult {
    data object Ok : ValidationResult()
    data class Invalid(val reason: ValidationError) : ValidationResult()
}
