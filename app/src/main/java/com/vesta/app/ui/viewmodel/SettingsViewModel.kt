package com.vesta.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vesta.app.data.model.DisplayCurrency
import com.vesta.app.data.repository.InvoiceRepository
import com.vesta.app.data.util.CurrencyConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val monthlyGoalText: String = "",
    val brandArgb: Int = InvoiceRepository.DEFAULT_BRAND_ARGB,
    val recentCountText: String = "5",
    val displayCurrency: DisplayCurrency = DisplayCurrency.EUR,
    val loaded: Boolean = false
)

class SettingsViewModel(
    private val repository: InvoiceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { load() }
    }

    suspend fun load() {
        val currency = repository.getDisplayCurrency()
        val goalEur = repository.getMonthlyGoal()
        val recent = repository.getRecentInvoicesCount()
        val brandArgb = repository.getBrandArgb()
        val goalDisplay = CurrencyConverter.toDisplay(goalEur, currency)
        _state.value = SettingsUiState(
            monthlyGoalText = CurrencyConverter.formatForInput(goalDisplay),
            brandArgb = brandArgb,
            recentCountText = recent.toString(),
            displayCurrency = currency,
            loaded = true
        )
    }

    fun setMonthlyGoalText(v: String) {
        _state.update { it.copy(monthlyGoalText = v) }
    }

    fun setBrandArgb(v: Int) {
        _state.update { it.copy(brandArgb = v) }
    }

    fun setRecentCountText(v: String) {
        _state.update { it.copy(recentCountText = v) }
    }

    fun setDisplayCurrency(v: DisplayCurrency) {
        _state.update { current ->
            val amountStr = current.monthlyGoalText.replace(",", ".").replace(" ", "").trim()
            val displayAmount = amountStr.toDoubleOrNull()
            val convertedText = if (displayAmount != null && displayAmount > 0) {
                val canonical = CurrencyConverter.toCanonical(displayAmount, current.displayCurrency)
                val newDisplay = CurrencyConverter.toDisplay(canonical, v)
                CurrencyConverter.formatForInput(newDisplay)
            } else {
                current.monthlyGoalText
            }
            current.copy(displayCurrency = v, monthlyGoalText = convertedText)
        }
    }

    suspend fun reload() {
        load()
    }

    suspend fun save(): Boolean {
        val s = _state.value
        val amountStr = s.monthlyGoalText.replace(",", ".").replace(" ", "").trim()
        val goalDisplay = amountStr.toDoubleOrNull()?.takeIf { it > 0 } ?: return false
        val goalEur = CurrencyConverter.toCanonical(goalDisplay, s.displayCurrency)
        val recent = s.recentCountText.trim().toIntOrNull()?.coerceIn(1, 20) ?: return false
        return try {
            repository.setMonthlyGoal(goalEur)
            repository.setBrandArgb(s.brandArgb)
            repository.setRecentInvoicesCount(recent)
            repository.setDisplayCurrency(s.displayCurrency)
            true
        } catch (_: Exception) {
            false
        }
    }
}

class SettingsViewModelFactory(
    private val repository: InvoiceRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        SettingsViewModel(repository) as T
}
