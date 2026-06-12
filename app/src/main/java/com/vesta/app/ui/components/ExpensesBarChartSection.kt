package com.vesta.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.vesta.app.R
import com.vesta.app.data.chart.BarPoint
import com.vesta.app.data.chart.ChartGranularity
import com.vesta.app.ui.theme.Card
import com.vesta.app.ui.theme.Design
import com.vesta.app.ui.theme.TextMuted
import com.vesta.app.ui.theme.TextPrimary
import com.vesta.app.ui.theme.TextSecondary
import com.vesta.app.ui.util.LocalCurrencyFormat
import com.vesta.app.ui.util.appLocale
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

// Sección del gráfico de gastos en el dashboard: mes, chips día/semana y barras dibujadas con Canvas.
@Composable
fun ExpensesBarChartSection(
    chartMonth: YearMonth,
    granularity: ChartGranularity,
    bars: List<BarPoint>,
    canGoToNextMonth: Boolean = true,
    onGranularityChange: (ChartGranularity) -> Unit,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    modifier: Modifier = Modifier
) {
    val monthTitle = chartMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", appLocale()))
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val money = LocalCurrencyFormat.current
    val total = bars.sumOf { it.amount }
    val viewLabel = stringResource(
        if (granularity == ChartGranularity.BY_DAY) R.string.chart_view_day else R.string.chart_view_week
    )
    val summaryDesc = stringResource(
        R.string.chart_content_description,
        monthTitle,
        viewLabel,
        money.formatChart(total)
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Card, RoundedCornerShape(Design.CardRadius))
            .padding(Design.CardContentPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onPreviousMonth) {
                Icon(
                    Icons.Default.ChevronLeft,
                    contentDescription = stringResource(R.string.chart_month_prev)
                )
            }
            Text(
                text = stringResource(R.string.chart_section_title),
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            IconButton(onClick = onNextMonth, enabled = canGoToNextMonth) {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = stringResource(R.string.chart_month_next),
                    tint = if (canGoToNextMonth) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        TextSecondary.copy(alpha = 0.35f)
                    }
                )
            }
        }
        Text(
            text = monthTitle,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            textAlign = TextAlign.Center
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = granularity == ChartGranularity.BY_DAY,
                onClick = { onGranularityChange(ChartGranularity.BY_DAY) },
                label = { Text(stringResource(R.string.chart_by_day)) },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = primary,
                    selectedLabelColor = onPrimary,
                    containerColor = Card,
                    labelColor = TextSecondary
                )
            )
            FilterChip(
                selected = granularity == ChartGranularity.BY_WEEK,
                onClick = { onGranularityChange(ChartGranularity.BY_WEEK) },
                label = { Text(stringResource(R.string.chart_by_week)) },
                modifier = Modifier.weight(1f),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = primary,
                    selectedLabelColor = onPrimary,
                    containerColor = Card,
                    labelColor = TextSecondary
                )
            )
        }

        if (total == 0.0 && bars.isNotEmpty()) {
            Text(
                stringResource(R.string.chart_empty_hint),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (bars.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { contentDescription = summaryDesc }
            ) {
                if (granularity == ChartGranularity.BY_DAY) {
                    DayChartWithScrollableLabels(bars = bars)
                } else {
                    WeekChartWithAmountsAndLabels(bars = bars)
                }
            }
        }
    }
}

// Modo día: muchas barras → scroll horizontal y ancho fijo por columna para que se lean las etiquetas.
@Composable
private fun DayChartWithScrollableLabels(bars: List<BarPoint>) {
    val money = LocalCurrencyFormat.current
    val slotDp = 36.dp
    val amountRowMinHeight = 22.dp
    val chartWidth = slotDp * bars.size.toFloat()
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
    ) {
        ExpensesBarChartInner(
            bars = bars,
            modifier = Modifier
                .width(chartWidth)
                .height(Design.ChartHeight)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row {
            bars.forEach { bar ->
                val cellDesc = if (bar.amount > 0) {
                    stringResource(R.string.chart_bar_day_cell_a11y_with_amount, bar.label, money.formatChart(bar.amount))
                } else {
                    stringResource(R.string.chart_bar_day_cell_a11y_no_spend, bar.label)
                }
                Box(
                    modifier = Modifier
                        .width(slotDp)
                        .semantics { contentDescription = cellDesc },
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .width(slotDp)
                                .height(amountRowMinHeight),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            if (bar.amount > 0) {
                                Text(
                                    text = money.formatChart(bar.amount),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Clip,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = bar.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// Modo semana: pocas barras → reparten el ancho con weight(1f), sin scroll.
@Composable
private fun WeekChartWithAmountsAndLabels(bars: List<BarPoint>) {
    val money = LocalCurrencyFormat.current
    val amountRowMinHeight = 22.dp
    ExpensesBarChart(bars = bars)
    Spacer(modifier = Modifier.height(8.dp))
    Row(modifier = Modifier.fillMaxWidth()) {
        bars.forEach { bar ->
            val cellDesc = if (bar.amount > 0) {
                stringResource(R.string.chart_bar_day_cell_a11y_with_amount, bar.label, money.formatChart(bar.amount))
            } else {
                stringResource(R.string.chart_bar_day_cell_a11y_no_spend, bar.label)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics { contentDescription = cellDesc },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(amountRowMinHeight),
                    contentAlignment = Alignment.TopCenter
                ) {
                    if (bar.amount > 0) {
                        Text(
                            text = money.formatChart(bar.amount),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = bar.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ExpensesBarChart(bars: List<BarPoint>) {
    ExpensesBarChartInner(
        bars = bars,
        modifier = Modifier
            .fillMaxWidth()
            .height(Design.ChartHeight)
    )
}

// Aquí pintamos las barras a mano: altura proporcional al máximo del mes (no librería de charts).
@Composable
private fun ExpensesBarChartInner(
    bars: List<BarPoint>,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val maxAmount = bars.maxOfOrNull { it.amount }?.takeIf { it > 0 } ?: 1.0
    Canvas(modifier = modifier) {
        val n = bars.size.coerceAtLeast(1)
        val slot = size.width / n
        val barW = slot * 0.55f
        val chartBottom = size.height - 4f
        val chartTop = 8f
        val chartH = chartBottom - chartTop

        bars.forEachIndexed { i, bar ->
            val h = (bar.amount / maxAmount * chartH).toFloat().coerceIn(0f, chartH)
            val left = i * slot + (slot - barW) / 2f
            val top = chartBottom - h
            drawRoundRect(
                color = primary,
                topLeft = Offset(left, top),
                size = Size(barW, h),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        drawLine(
            color = TextMuted.copy(alpha = 0.35f),
            start = Offset(0f, chartBottom),
            end = Offset(size.width, chartBottom),
            strokeWidth = 1f
        )
    }
}
