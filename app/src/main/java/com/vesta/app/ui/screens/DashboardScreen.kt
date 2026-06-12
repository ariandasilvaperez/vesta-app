package com.vesta.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.vesta.app.R
import com.vesta.app.data.chart.ChartGranularity
import com.vesta.app.ui.components.ExpensesBarChartSection
import com.vesta.app.ui.components.InvoiceCard
import com.vesta.app.ui.theme.Card
import com.vesta.app.ui.theme.Design
import com.vesta.app.ui.theme.TextPrimary
import com.vesta.app.ui.theme.TextSecondary
import com.vesta.app.ui.util.LocalCurrencyFormat
import com.vesta.app.ui.viewmodel.DashboardState
import kotlinx.coroutines.flow.StateFlow
import com.vesta.app.ui.util.appLocale
import java.text.SimpleDateFormat
import java.time.YearMonth
import java.time.ZoneId
import java.util.Date

// Home de Vesta: presupuesto del mes, gráfico de gastos y últimas facturas.
// El estado viene del ViewModel (StateFlow); esta pantalla solo compone la UI.
@Composable
fun DashboardScreen(
    state: StateFlow<DashboardState>,
    refreshTrigger: Int = 0,
    onRefresh: suspend () -> Unit,
    onViewAll: () -> Unit,
    onAddInvoice: () -> Unit,
    onInvoiceClick: (Long) -> Unit,
    onChartGranularityChange: (ChartGranularity) -> Unit,
    onChartMonthPrevious: () -> Unit,
    onChartMonthNext: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val s by state.collectAsState()
    val primary = MaterialTheme.colorScheme.primary
    val money = LocalCurrencyFormat.current
    // Refresca al montar y cuando cambia refreshTrigger (p. ej. al volver del formulario).
    LaunchedEffect(Unit) {
        onRefresh()
    }
    LaunchedEffect(refreshTrigger) {
        onRefresh()
    }
    // Box para superponer el FAB sobre el LazyColumn sin perder scroll.
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(Design.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            item {
                Text(
                    stringResource(R.string.brand_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.dashboard),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Card)
                            .clickable(onClick = onOpenSettings),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings),
                            tint = TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            stringResource(R.string.budget_overview),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            stringResource(
                                R.string.budget_left,
                                money.formatCompact(kotlin.math.max(0.0, s.monthlyGoal - s.spentThisMonth))
                            ),
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            stringResource(R.string.monthly_goal),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            money.formatCompact(s.monthlyGoal),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                // Barra de progreso: ancho proporcional al gasto vs objetivo (coerce para no pasarse).
                val progress = if (s.monthlyGoal > 0) {
                    (s.spentThisMonth / s.monthlyGoal).toFloat().coerceIn(0f, 1f)
                } else {
                    0f
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(16.dp)
                        .clip(RoundedCornerShape(Design.CardRadius))
                        .background(Card)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(16.dp)
                            .clip(RoundedCornerShape(Design.CardRadius))
                            .background(primary)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        stringResource(R.string.budget_spent, money.formatCompact(s.spentThisMonth)),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        SimpleDateFormat("MMMM yyyy", appLocale()).format(Date()),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                // Gráfico de barras (componente aparte); el mes y la granularidad los controla el VM.
                ExpensesBarChartSection(
                    chartMonth = s.selectedChartMonth,
                    granularity = s.chartGranularity,
                    bars = s.chartBars,
                    canGoToNextMonth = s.selectedChartMonth < YearMonth.now(ZoneId.systemDefault()),
                    onGranularityChange = onChartGranularityChange,
                    onPreviousMonth = onChartMonthPrevious,
                    onNextMonth = onChartMonthNext,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(32.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(R.string.recent_invoices),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Text(
                        stringResource(R.string.view_all),
                        style = MaterialTheme.typography.labelLarge,
                        color = primary,
                        modifier = Modifier.padding(8.dp).clickable(onClick = onViewAll)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            items(s.recentInvoices, key = { it.id }) { invoice ->
                InvoiceCard(invoice = invoice, onClick = { onInvoiceClick(invoice.id) })
                Spacer(modifier = Modifier.height(16.dp))
            }

            if (s.recentInvoices.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.no_invoices_yet_add),
                        color = TextSecondary,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        FloatingActionButton(
            onClick = onAddInvoice,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = Design.ScreenPadding, bottom = Design.FabBottomPadding),
            shape = CircleShape,
            containerColor = primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = stringResource(R.string.add),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}
