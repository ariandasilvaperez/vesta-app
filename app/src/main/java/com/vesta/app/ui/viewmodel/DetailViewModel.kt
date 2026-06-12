package com.vesta.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vesta.app.data.model.InvoiceWithProducts
import com.vesta.app.data.repository.InvoiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DetailLoadState {
    data object Loading : DetailLoadState()
    data class Loaded(val detail: InvoiceWithProducts) : DetailLoadState()
    data object NotFound : DetailLoadState()
}

sealed class DeleteInvoiceResult {
    data object Ok : DeleteInvoiceResult()
    data object Failed : DeleteInvoiceResult()
}

// detalle de una factura concreta (id fijo de la ruta)
class DetailViewModel(
    private val repository: InvoiceRepository,
    invoiceId: Long
) : ViewModel() {

    private val id: Long = invoiceId

    private val _loadState = MutableStateFlow<DetailLoadState>(DetailLoadState.Loading)
    val loadState: StateFlow<DetailLoadState> = _loadState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _loadState.value = DetailLoadState.Loading
            val wp = repository.getInvoiceWithProducts(id)
            _loadState.value = if (wp != null) {
                DetailLoadState.Loaded(wp)
            } else {
                DetailLoadState.NotFound
            }
        }
    }

    // callback en vez de StateFlow porque la UI solo necesita el resultado una vez
    fun delete(onResult: (DeleteInvoiceResult) -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteInvoice(id)
                onResult(DeleteInvoiceResult.Ok)
            } catch (_: Exception) {
                onResult(DeleteInvoiceResult.Failed)
            }
        }
    }
}

class DetailViewModelFactory(
    private val repository: InvoiceRepository,
    private val invoiceId: Long
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        DetailViewModel(repository, invoiceId) as T
}
