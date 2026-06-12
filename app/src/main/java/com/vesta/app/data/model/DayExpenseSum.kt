package com.vesta.app.data.model

import androidx.room.ColumnInfo

/**
 * Resultado de la query que agrupa gastos por día del mes (1–31).
 * Room mapea las columnas del SELECT a esto.
 */
data class DayExpenseSum(
    @ColumnInfo(name = "dayOfMonth") val dayOfMonth: Int,
    @ColumnInfo(name = "total") val total: Double
)
