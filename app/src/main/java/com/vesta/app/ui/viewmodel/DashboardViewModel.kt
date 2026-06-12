package com.vesta.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vesta.app.data.chart.BarPoint
import com.vesta.app.data.chart.ChartGranularity
import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.YearMonth
import java.time.ZoneId

data class DashboardState(
    val recentInvoices: List<Invoice> = emptyList(),
    val monthlyGoal: Double = 3000.0,
    val spentThisMonth: Double = 0.0,
    val selectedChartMonth: YearMonth = YearMonth.now(ZoneId.systemDefault()),
    val chartGranularity: ChartGranularity = ChartGranularity.BY_DAY,
    val chartBars: List<BarPoint> = emptyList()
)

// datos del panel principal: resumen, gráfico y facturas recientes
class DashboardViewModel(private val repository: InvoiceRepository) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    init {
        viewModelScope.launch { load() }
    }

    // Carga todo el estado del dashboard:
    // 1. objetivo mensual (ajustes)
    // 2. gastado = total de gastos registrados (no filtra por mes de vencimiento)
    // 3. restante = objetivo - gastado
    // 4. barra de progreso = gastado / objetivo
    suspend fun load() {
        val monthlyGoal = repository.getMonthlyGoal()
        val totalSpent = repository.getTotalExpenses()
        val recentCount = repository.getRecentInvoicesCount()
        val recent = repository.getRecentList(recentCount)
        val now = currentMonth()
        val storedChartMonth = repository.getChartSelectedMonthStored()
        // no dejamos elegir un mes futuro en el gráfico
        val chartMonth = if (storedChartMonth.isAfter(now)) now else storedChartMonth
        if (chartMonth != storedChartMonth) {
            repository.setChartSelectedMonthStored(chartMonth)
        }
        val chartGranularity = repository.getChartGranularityStored()
        _state.update {
            it.copy(
                monthlyGoal = monthlyGoal,
                spentThisMonth = totalSpent,
                recentInvoices = recent,
                selectedChartMonth = chartMonth,
                chartGranularity = chartGranularity
            )
        }
        refreshChart()
    }

    private suspend fun refreshChart() {
        val st = _state.value
        val points = repository.getExpenseChartPoints(st.selectedChartMonth, st.chartGranularity)
        _state.update { it.copy(chartBars = points) }
    }

    fun setChartGranularity(granularity: ChartGranularity) {
        viewModelScope.launch {
            repository.setChartGranularityStored(granularity)
            _state.update { it.copy(chartGranularity = granularity) }
            refreshChart()
        }
    }

    fun selectPreviousChartMonth() {
        viewModelScope.launch {
            val newMonth = _state.value.selectedChartMonth.minusMonths(1)
            repository.setChartSelectedMonthStored(newMonth)
            _state.update { it.copy(selectedChartMonth = newMonth) }
            refreshChart()
        }
    }

    fun selectNextChartMonth() {
        viewModelScope.launch {
            val now = currentMonth()
            val newMonth = _state.value.selectedChartMonth.plusMonths(1)
            if (newMonth.isAfter(now)) return@launch // tampoco avanzamos más allá del mes actual
            repository.setChartSelectedMonthStored(newMonth)
            _state.update { it.copy(selectedChartMonth = newMonth) }
            refreshChart()
        }
    }

    private fun currentMonth(): YearMonth = YearMonth.now(ZoneId.systemDefault())
}

class DashboardViewModelFactory(private val repository: InvoiceRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = DashboardViewModel(repository) as T
}
