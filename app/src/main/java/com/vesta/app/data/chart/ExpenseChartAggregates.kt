package com.vesta.app.data.chart

import com.vesta.app.data.model.DayExpenseSum
import java.time.YearMonth

object ExpenseChartAggregates {

    fun dailySeriesWithZeros(rows: List<DayExpenseSum>, daysInMonth: Int): List<Double> {
        val byDay = rows.associate { it.dayOfMonth to it.total }
        return (1..daysInMonth).map { day -> byDay[day] ?: 0.0 }
    }

    /**
     * Spec buckets: days 1–7, 8–14, 15–21, 22–28, then remainder (29–N).
     */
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
