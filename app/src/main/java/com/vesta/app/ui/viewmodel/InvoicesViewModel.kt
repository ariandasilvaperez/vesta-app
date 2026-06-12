package com.vesta.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.repository.InvoiceRepository
import com.vesta.app.data.validation.SearchSanitizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import androidx.lifecycle.viewModelScope

// listado con búsqueda reactiva
class InvoicesViewModel(private val repository: InvoiceRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _invoices = MutableStateFlow<List<Invoice>>(emptyList())
    val invoices: StateFlow<List<Invoice>> = _invoices.asStateFlow()

    init {
        _searchQuery
            .debounce(200) // espero 200ms para no spamear la BD al escribir
            .distinctUntilChanged()
            .flatMapLatest { query -> repository.searchInvoices(query) } // si cambia la query, cancelo la búsqueda anterior
            .onEach { _invoices.value = it }
            .launchIn(viewModelScope)
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = SearchSanitizer.sanitize(query)
    }
}

class InvoicesViewModelFactory(private val repository: InvoiceRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = InvoicesViewModel(repository) as T
}
