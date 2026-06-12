package com.vesta.app.data.chart

// Granularidad del gráfico de gastos: día a día o agrupado por semanas
enum class ChartGranularity {
    BY_DAY,
    BY_WEEK
}

/* Punto de una barra del chart: posición, etiqueta del eje X e importe */
data class BarPoint(
    val index: Int,
    val label: String,
    val amount: Double
)
