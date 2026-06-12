package com.vesta.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vesta.app.data.model.AppLanguage
import com.vesta.app.data.model.DisplayCurrency
import com.vesta.app.data.repository.InvoiceRepository
import com.vesta.app.data.util.CurrencyConverter
import com.vesta.app.data.util.NumericInputFilter
import com.vesta.app.data.validation.SettingsValidator
import com.vesta.app.data.validation.ValidationResult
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
    val appLanguage: AppLanguage = AppLanguage.EN,
    val loaded: Boolean = false
)

sealed class SaveSettingsResult {
    data object Invalid : SaveSettingsResult()
    data object PersistenceFailed : SaveSettingsResult()
    data class Ok(val languageChanged: Boolean) : SaveSettingsResult()
}

// lo que MainActivity necesita aplicar al guardar (tema, moneda, idioma)
data class SettingsSavedOutcome(
    val brandArgb: Int,
    val displayCurrency: DisplayCurrency,
    val appLanguage: AppLanguage,
    val languageChanged: Boolean
)

class SettingsViewModel(
    private val repository: InvoiceRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    // guardamos el idioma al abrir la pantalla para saber si hay que recrear la Activity
    private var languageAtLoad: AppLanguage = AppLanguage.EN

    init {
        viewModelScope.launch { load() }
    }

    suspend fun load() {
        val currency = repository.getDisplayCurrency()
        val language = repository.getAppLanguage()
        languageAtLoad = language
        val goalEur = repository.getMonthlyGoal() // en BD siempre EUR
        val recent = repository.getRecentInvoicesCount()
        val brandArgb = repository.getBrandArgb()
        val goalDisplay = CurrencyConverter.toDisplay(goalEur, currency)
        _state.value = SettingsUiState(
            monthlyGoalText = CurrencyConverter.formatForInput(goalDisplay),
            brandArgb = brandArgb,
            recentCountText = recent.toString(),
            displayCurrency = currency,
            appLanguage = language,
            loaded = true
        )
    }

    fun setMonthlyGoalText(v: String) {
        _state.update { it.copy(monthlyGoalText = NumericInputFilter.filterDecimal(v)) }
    }

    fun setBrandArgb(v: Int) {
        _state.update { it.copy(brandArgb = v) }
    }

    fun setRecentCountText(v: String) {
        _state.update { it.copy(recentCountText = NumericInputFilter.filterInteger(v, maxLength = 2)) }
    }

    fun setAppLanguage(v: AppLanguage) {
        _state.update { it.copy(appLanguage = v) }
    }

    fun setDisplayCurrency(v: DisplayCurrency) {
        _state.update { current ->
            val amountStr = current.monthlyGoalText.replace(",", ".").replace(" ", "").trim()
            val displayAmount = amountStr.toDoubleOrNull()
            // al cambiar moneda convertimos el objetivo para que el número "signifique lo mismo"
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

    suspend fun save(): SaveSettingsResult {
        val s = _state.value
        val goalDisplay = SettingsValidator.parseMonthlyGoalText(s.monthlyGoalText)
        val recent = SettingsValidator.parseRecentCountText(s.recentCountText)
        val validation = SettingsValidator.validate(
            SettingsValidator.SettingsInput(
                monthlyGoalDisplay = goalDisplay ?: 0.0,
                recentCount = recent ?: 0
            )
        )
        if (validation is ValidationResult.Invalid) return SaveSettingsResult.Invalid
        val goalEur = CurrencyConverter.toCanonical(goalDisplay!!, s.displayCurrency)
        return try {
            repository.setMonthlyGoal(goalEur)
            repository.setBrandArgb(s.brandArgb)
            repository.setRecentInvoicesCount(recent!!)
            repository.setDisplayCurrency(s.displayCurrency)
            val languageChanged = s.appLanguage != languageAtLoad
            repository.setAppLanguage(s.appLanguage)
            if (languageChanged) languageAtLoad = s.appLanguage
            SaveSettingsResult.Ok(languageChanged = languageChanged)
        } catch (_: Exception) {
            SaveSettingsResult.PersistenceFailed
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
