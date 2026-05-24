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

class DashboardViewModel(private val repository: InvoiceRepository) : ViewModel() {

    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()

    init {
        viewModelScope.launch { load() }
    }

    /**
     * 1. Presupuesto del mes (configurado)
     * 2. Total gastado = suma de todos los gastos en la BD (facturas type = expense)
     * 3. Lo que queda = presupuesto - total gastado
     * 4. Barra de progreso = total gastado / presupuesto
     */
    suspend fun load() {
        val presupuestoDelMes = repository.getMonthlyGoal()
        val totalGastado = repository.getTotalExpenses()
        val recentCount = repository.getRecentInvoicesCount()
        val recent = repository.getRecentList(recentCount)
        val chartMonth = repository.getChartSelectedMonthStored()
        val chartGranularity = repository.getChartGranularityStored()
        _state.update {
            it.copy(
                monthlyGoal = presupuestoDelMes,
                spentThisMonth = totalGastado,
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
            val newMonth = _state.value.selectedChartMonth.plusMonths(1)
            repository.setChartSelectedMonthStored(newMonth)
            _state.update { it.copy(selectedChartMonth = newMonth) }
            refreshChart()
        }
    }
}

class DashboardViewModelFactory(private val repository: InvoiceRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = DashboardViewModel(repository) as T
}
