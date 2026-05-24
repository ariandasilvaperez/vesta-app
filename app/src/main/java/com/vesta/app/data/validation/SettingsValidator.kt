package com.vesta.app.data.validation

object SettingsValidator {

    const val MAX_MONTHLY_GOAL = 999_999_999.0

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

    fun parseMonthlyGoalText(text: String): Double? =
        text.replace(",", ".").replace(" ", "").trim().toDoubleOrNull()

    fun parseRecentCountText(text: String): Int? =
        text.trim().toIntOrNull()?.coerceIn(1, 20)
}
