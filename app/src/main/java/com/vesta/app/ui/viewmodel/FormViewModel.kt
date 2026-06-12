package com.vesta.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.model.InvoiceProductInput
import com.vesta.app.data.repository.InvoiceRepository
import com.vesta.app.data.util.CurrencyConverter
import com.vesta.app.data.util.NumericInputFilter
import com.vesta.app.data.validation.DateValidator
import com.vesta.app.data.validation.InvoiceValidator
import com.vesta.app.data.validation.ProductValidator
import com.vesta.app.data.validation.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// una línea de producto en el formulario (todo en String porque viene del TextField)
data class ProductLineState(
    val name: String = "",
    val quantity: String = "1",
    val unitPrice: String = ""
)

data class FormState(
    val amount: String = "",
    val clientName: String = "",
    val dueDate: String = "",
    val description: String = "",
    val products: List<ProductLineState> = emptyList()
)

sealed class FormLoadState {
    data object Loading : FormLoadState()
    data object Ready : FormLoadState()
    data object NotFound : FormLoadState() // edit con id que ya no existe en BD
}

sealed class SaveInvoiceResult {
    data object Ok : SaveInvoiceResult()
    data object ValidationFailed : SaveInvoiceResult()
    data object PersistenceFailed : SaveInvoiceResult()
}

// ViewModel del formulario crear/editar factura
class FormViewModel(
    private val repository: InvoiceRepository,
    private val editId: Long? // null = alta nueva, Long = edición
) : ViewModel() {

    val isEdit: Boolean
        get() = editId != null

    private val _state = MutableStateFlow(FormState())
    val state: StateFlow<FormState> = _state.asStateFlow()

    private val _loadState = MutableStateFlow(
        if (isEdit) FormLoadState.Loading else FormLoadState.Ready
    )
    val loadState: StateFlow<FormLoadState> = _loadState.asStateFlow()

    init {
        editId?.let { id ->
            viewModelScope.launch {
                val currency = repository.getDisplayCurrency()
                val wp = repository.getInvoiceWithProducts(id)
                if (wp == null) {
                    _loadState.value = FormLoadState.NotFound
                } else {
                    val inv = wp.invoice
                    // de EUR (canónico en BD) a la moneda que ve el usuario
                    _state.value = FormState(
                        amount = CurrencyConverter.formatForInput(
                            CurrencyConverter.toDisplay(inv.amount, currency)
                        ),
                        clientName = inv.clientName,
                        dueDate = inv.dueDate.take(10), // solo yyyy-MM-dd, sin hora
                        description = inv.description ?: "",
                        products = wp.products.map { p ->
                            ProductLineState(
                                name = p.name,
                                quantity = CurrencyConverter.formatForInput(p.quantity),
                                unitPrice = CurrencyConverter.formatForInput(
                                    CurrencyConverter.toDisplay(p.unitPrice, currency)
                                )
                            )
                        }
                    )
                    _loadState.value = FormLoadState.Ready
                }
            }
        }
    }

    fun setAmount(v: String) {
        _state.value = _state.value.copy(amount = NumericInputFilter.filterDecimal(v))
    }
    fun setClientName(v: String) {
        _state.value = _state.value.copy(clientName = v.take(InvoiceValidator.MAX_CLIENT_NAME_LENGTH))
    }
    fun setDueDate(v: String) {
        _state.value = _state.value.copy(dueDate = NumericInputFilter.filterIsoDate(v))
    }
    fun setDescription(v: String) {
        _state.value = _state.value.copy(description = v.take(InvoiceValidator.MAX_DESCRIPTION_LENGTH))
    }

    fun addProductLine() {
        val list = _state.value.products + ProductLineState()
        _state.value = _state.value.copy(products = list)
        refreshAmountFromProducts()
    }

    fun removeProductLine(index: Int) {
        val list = _state.value.products.toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            _state.value = _state.value.copy(products = list)
            refreshAmountFromProducts()
        }
    }

    fun setProductName(index: Int, v: String) {
        updateProductLine(index) { it.copy(name = v.take(ProductValidator.MAX_NAME_LENGTH)) }
    }

    fun setProductQuantity(index: Int, v: String) {
        updateProductLine(index) { it.copy(quantity = NumericInputFilter.filterDecimal(v)) }
    }

    fun setProductUnitPrice(index: Int, v: String) {
        updateProductLine(index) { it.copy(unitPrice = NumericInputFilter.filterDecimal(v)) }
    }

    private fun updateProductLine(index: Int, block: (ProductLineState) -> ProductLineState) {
        val list = _state.value.products.toMutableList()
        if (index !in list.indices) return
        list[index] = block(list[index])
        _state.value = _state.value.copy(products = list)
        refreshAmountFromProducts()
    }

    // si hay productos con nombre, el importe total se calcula solo (no lo editas a mano)
    private fun refreshAmountFromProducts() {
        val s = _state.value
        val parsed = parseProductInputs(s, forSave = false) ?: return
        when {
            parsed.isEmpty() -> { /* no named lines */ }
            else -> {
                val sum = parsed.sumOf { it.quantity * it.unitPrice }
                if (sum > 0) {
                    _state.value = s.copy(amount = CurrencyConverter.formatForInput(sum))
                }
            }
        }
    }

    suspend fun save(): SaveInvoiceResult {
        if (_loadState.value == FormLoadState.NotFound) return SaveInvoiceResult.ValidationFailed
        val s = _state.value
        val currency = repository.getDisplayCurrency()
        val productsDisplay = parseProductInputs(s, forSave = true)
            ?: return SaveInvoiceResult.ValidationFailed
        // otra vez a EUR antes de guardar — la BD siempre en canónico
        val products = productsDisplay.map {
            InvoiceProductInput(
                name = it.name,
                quantity = it.quantity,
                unitPrice = CurrencyConverter.toCanonical(it.unitPrice, currency),
                sortOrder = it.sortOrder
            )
        }
        val amount = if (products.isNotEmpty()) {
            products.sumOf { it.quantity * it.unitPrice }.takeIf { it > 0 }
                ?: return SaveInvoiceResult.ValidationFailed
        } else {
            // factura sin líneas de producto: importe manual del campo amount
            val amountStr = s.amount.replace(",", ".").replace(" ", "").trim()
            val displayAmount = amountStr.toDoubleOrNull()?.takeIf { it > 0 }
                ?: return SaveInvoiceResult.ValidationFailed
            CurrencyConverter.toCanonical(displayAmount, currency)
        }
        val dueDate = DateValidator.resolveDueDate(s.dueDate)
            ?: return SaveInvoiceResult.ValidationFailed
        val invoice = Invoice(
            id = editId ?: 0L,
            amount = amount,
            clientName = s.clientName.trim(),
            dueDate = dueDate,
            description = s.description.ifBlank { null }
        )
        val validation = InvoiceValidator.validateForSave(invoice, products)
        if (validation is ValidationResult.Invalid) return SaveInvoiceResult.ValidationFailed
        return try {
            if (isEdit) {
                repository.updateInvoiceWithProducts(invoice, products)
            } else {
                repository.insertInvoiceWithProducts(invoice, products)
            }
            SaveInvoiceResult.Ok
        } catch (_: Exception) {
            SaveInvoiceResult.PersistenceFailed
        }
    }

    private fun parseProductInputs(s: FormState, forSave: Boolean): List<InvoiceProductInput>? {
        val lines = s.products.map {
            ProductValidator.ProductLineInput(it.name, it.quantity, it.unitPrice)
        }
        return ProductValidator.parseProductInputs(lines, forSave)
    }
}

// Factory porque FormViewModel necesita editId que viene de la ruta de navegación
class FormViewModelFactory(
    private val repository: InvoiceRepository,
    private val editId: Long?
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        FormViewModel(repository, editId) as T
}
