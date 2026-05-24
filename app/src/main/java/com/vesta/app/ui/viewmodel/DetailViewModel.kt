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

class DetailViewModel(
    private val repository: InvoiceRepository,
    invoiceId: Long
) : ViewModel() {

    private val id: Long = invoiceId

    private val _detail = MutableStateFlow<InvoiceWithProducts?>(null)
    val detail: StateFlow<InvoiceWithProducts?> = _detail.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _detail.value = repository.getInvoiceWithProducts(id)
        }
    }

    fun delete(onDone: () -> Unit) {
        viewModelScope.launch {
            repository.deleteInvoice(id)
            onDone()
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
