package com.vesta.app.data.validation

// Validación de ajustes (objetivo mensual, cuántas recientes mostrar...)
object SettingsValidator {

    const val MAX_MONTHLY_GOAL = 999_999_999.0 // límite absurdo pero evita overflow raro

    data class SettingsInput(
        val monthlyGoalDisplay: Double,
        val recentCount: Int
    )

    fun validateMonthlyGoal(displayAmount: Double?): ValidationResult {
        if (displayAmount == null || displayAmount <= 0 || displayAmount > MAX_MONTHLY_GOAL) {
            return ValidationResult.Invalid(ValidationError.MONTHLY_GOAL_INVALID)
        }
        return ValidationResult.Ok
    }

    fun validateRecentCount(count: Int?): ValidationResult {
        // entre 1 y 20, si no la lista se llena demasiado o queda vacía
        if (count == null || count !in 1..20) {
            return ValidationResult.Invalid(ValidationError.RECENT_COUNT_INVALID)
        }
        return ValidationResult.Ok
    }

    fun validate(input: SettingsInput): ValidationResult {
        val goalResult = validateMonthlyGoal(input.monthlyGoalDisplay)
        if (goalResult is ValidationResult.Invalid) return goalResult
        return validateRecentCount(input.recentCount)
    }

    // Acepta coma o punto decimal (usuarios españoles vs teclado US)
    fun parseMonthlyGoalText(text: String): Double? =
        text.replace(",", ".").replace(" ", "").trim().toDoubleOrNull()

    fun parseRecentCountText(text: String): Int? =
        text.trim().toIntOrNull()?.coerceIn(1, 20)
}
