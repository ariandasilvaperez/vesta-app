package com.vesta.app.data.chart

enum class ChartGranularity {
    BY_DAY,
    BY_WEEK
}

data class BarPoint(
    val index: Int,
    val label: String,
    val amount: Double
)
