package com.vesta.app.data.chart

import com.vesta.app.data.model.DayExpenseSum
import java.time.YearMonth

// Utilidades para montar los datos del gráfico de gastos (rellenar huecos, semanas, etc.)
object ExpenseChartAggregates {

    /**
     * La query solo devuelve días con gasto; aquí rellenamos con 0 los que no tienen nada
     * para que el chart no se quede con huecos raros.
     */
    fun dailySeriesWithZeros(rows: List<DayExpenseSum>, daysInMonth: Int): List<Double> {
        val byDay = rows.associate { it.dayOfMonth to it.total }
        return (1..daysInMonth).map { day -> byDay[day] ?: 0.0 }
    }

    /* Trocea la serie diaria en bloques de 7 días (1-7, 8-14, 15-21...) y suma cada bloque */
    fun toWeeklyBuckets(daily: List<Double>): List<Double> {
        if (daily.isEmpty()) return emptyList()
        val buckets = mutableListOf<Double>()
        var i = 0
        while (i < daily.size) {
            val end = minOf(i + 7, daily.size)
            buckets.add(daily.subList(i, end).sum())
            i = end
        }
        return buckets
    }

    // Etiqueta tipo "1–7" o "22–28" para el eje X en modo semanal
    fun weekLabel(weekIndex: Int, daysInMonth: Int): String {
        val startDay = weekIndex * 7 + 1
        val endDay = minOf(startDay + 6, daysInMonth)
        return "$startDay–$endDay"
    }

    fun buildBarPoints(
        ym: YearMonth,
        granularity: ChartGranularity,
        daily: List<Double>
    ): List<BarPoint> {
        val daysInMonth = ym.lengthOfMonth()
        return when (granularity) {
            ChartGranularity.BY_DAY -> daily.mapIndexed { idx, amount ->
                BarPoint(index = idx, label = "${idx + 1}", amount = amount)
            }
            ChartGranularity.BY_WEEK -> {
                val weeks = toWeeklyBuckets(daily)
                weeks.mapIndexed { idx, amount ->
                    BarPoint(
                        index = idx,
                        label = weekLabel(idx, daysInMonth),
                        amount = amount
                    )
                }
            }
        }
    }
}
