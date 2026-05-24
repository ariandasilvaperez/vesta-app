package com.vesta.app.data.model

import androidx.room.ColumnInfo

/**
 * Row mapping for daily expense aggregation queries (day of month 1–31).
 */
data class DayExpenseSum(
    @ColumnInfo(name = "dayOfMonth") val dayOfMonth: Int,
    @ColumnInfo(name = "total") val total: Double
)
