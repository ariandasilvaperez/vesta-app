package com.vesta.app.data.chart

import com.vesta.app.data.model.DayExpenseSum
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.YearMonth

// Tests del gráfico — son lógica pura sin Android, por eso van aquí y no en instrumented.
// Los hice después de liarme con los días vacíos en el chart en el emulador.
class ExpenseChartAggregatesTest {

    @Test
    fun dailySeriesWithZeros_fillsMissingDays() {
        // solo hay gasto el día 1 y 3; el resto debería salir a 0
        val rows = listOf(DayExpenseSum(1, 10.0), DayExpenseSum(3, 5.0))
        val daily = ExpenseChartAggregates.dailySeriesWithZeros(rows, 31)
        assertEquals(31, daily.size)
        assertEquals(10.0, daily[0], 0.001)
        assertEquals(0.0, daily[1], 0.001)
        assertEquals(5.0, daily[2], 0.001)
    }

    @Test
    fun toWeeklyBuckets_february28() {
        // febrero corto = 4 semanas de 7 días justas
        val daily = (1..28).map { 1.0 }
        val weeks = ExpenseChartAggregates.toWeeklyBuckets(daily)
        assertEquals(4, weeks.size)
        weeks.forEach { assertEquals(7.0, it, 0.001) }
    }

    @Test
    fun toWeeklyBuckets_january31() {
        // enero largo = 5 buckets (el último solo tiene 3 días)
        val daily = List(31) { 0.0 }
        val weeks = ExpenseChartAggregates.toWeeklyBuckets(daily)
        assertEquals(5, weeks.size)
        assertEquals(0.0, weeks[0], 0.001)
        assertEquals(0.0, weeks[4], 0.001)
    }

    @Test
    fun buildBarPoints_weekLabels() {
        // compruebo que las etiquetas del eje X salen como "1–7" y "29–31"
        val ym = YearMonth.of(2025, 1)
        val daily = List(31) { 0.0 }
        val points = ExpenseChartAggregates.buildBarPoints(ym, ChartGranularity.BY_WEEK, daily)
        assertEquals(5, points.size)
        assertEquals("1–7", points[0].label)
        assertEquals("29–31", points[4].label)
    }
}
