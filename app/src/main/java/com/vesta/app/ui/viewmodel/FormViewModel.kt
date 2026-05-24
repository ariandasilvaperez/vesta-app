package com.vesta.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.model.InvoiceProductInput
import com.vesta.app.data.repository.InvoiceRepository
import com.vesta.app.data.util.CurrencyConverter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProductLineState(
    val name: String = "",
    val quantity: String = "1",
    val unitPrice: String = ""
)

data class FormState(
    val amount: String = "",
    val clientName: String = "",
    val dueDate: String = "",
    val category: String = "",
    val description: String = "",
    val type: String = "expense",
    val products: List<ProductLineState> = emptyList()
)

class FormViewModel(
    private val repository: InvoiceRepository,
    private val editId: Long?
) : ViewModel() {

    val isEdit: Boolean
        get() = editId != null

    private val _state = MutableStateFlow(FormState())
    val state: StateFlow<FormState> = _state.asStateFlow()

    private val _loadedForEdit = MutableStateFlow(!isEdit)
    val loadedForEdit: StateFlow<Boolean> = _loadedForEdit.asStateFlow()

    init {
        editId?.let { id ->
            viewModelScope.launch {
                val currency = repository.getDisplayCurrency()
                repository.getInvoiceWithProducts(id)?.let { wp ->
                    val inv = wp.invoice
                    _state.value = FormState(
                        amount = CurrencyConverter.formatForInput(
                            CurrencyConverter.toDisplay(inv.amount, currency)
                        ),
                        clientName = inv.clientName,
                        dueDate = inv.dueDate.take(10),
                        category = inv.category ?: "",
                        description = inv.description ?: "",
                        type = inv.type,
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
                }
                _loadedForEdit.value = true
            }
        }
    }

    fun setAmount(v: String) { _state.value = _state.value.copy(amount = v) }
    fun setClientName(v: String) { _state.value = _state.value.copy(clientName = v) }
    fun setDueDate(v: String) { _state.value = _state.value.copy(dueDate = v) }
    fun setCategory(v: String) { _state.value = _state.value.copy(category = v) }
    fun setDescription(v: String) { _state.value = _state.value.copy(description = v) }
    fun setType(v: String) { _state.value = _state.value.copy(type = v) }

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
        updateProductLine(index) { it.copy(name = v) }
    }

    fun setProductQuantity(index: Int, v: String) {
        updateProductLine(index) { it.copy(quantity = v) }
    }

    fun setProductUnitPrice(index: Int, v: String) {
        updateProductLine(index) { it.copy(unitPrice = v) }
    }

    private fun updateProductLine(index: Int, block: (ProductLineState) -> ProductLineState) {
        val list = _state.value.products.toMutableList()
        if (index !in list.indices) return
        list[index] = block(list[index])
        _state.value = _state.value.copy(products = list)
        refreshAmountFromProducts()
    }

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

    suspend fun save(): Boolean {
        val s = _state.value
        val currency = repository.getDisplayCurrency()
        val productsDisplay = parseProductInputs(s, forSave = true) ?: return false
        val products = productsDisplay.map {
            InvoiceProductInput(
                name = it.name,
                quantity = it.quantity,
                unitPrice = CurrencyConverter.toCanonical(it.unitPrice, currency),
                sortOrder = it.sortOrder
            )
        }
        val amount = if (products.isNotEmpty()) {
            products.sumOf { it.quantity * it.unitPrice }.takeIf { it > 0 } ?: return false
        } else {
            val amountStr = s.amount.replace(",", ".").replace(" ", "").trim()
            val displayAmount = amountStr.toDoubleOrNull()?.takeIf { it > 0 } ?: return false
            CurrencyConverter.toCanonical(displayAmount, currency)
        }
        if (s.clientName.isBlank()) return false
        if (s.dueDate.isBlank()) return false
        val invoice = Invoice(
            id = editId ?: 0L,
            amount = amount,
            clientName = s.clientName.trim(),
            dueDate = s.dueDate.trim().take(10),
            category = s.category.ifBlank { null },
            description = s.description.ifBlank { null },
            type = s.type
        )
        return try {
            if (isEdit) {
                repository.updateInvoiceWithProducts(invoice, products)
            } else {
                repository.insertInvoiceWithProducts(invoice, products)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * null = a row with a name has invalid quantity/price; empty = no product lines (use manual amount).
     * When [forSave] is false, partial invalid rows are skipped instead of failing.
     */
    private fun parseProductInputs(s: FormState, forSave: Boolean): List<InvoiceProductInput>? {
        val out = mutableListOf<InvoiceProductInput>()
        for (line in s.products) {
            if (line.name.isBlank()) continue
            val q = parseDecimal(line.quantity)
            if (q == null) {
                if (forSave) return null else continue
            }
            val p = parseDecimal(line.unitPrice)
            if (p == null) {
                if (forSave) return null else continue
            }
            if (q <= 0 || p < 0) {
                if (forSave) return null else continue
            }
            out.add(InvoiceProductInput(line.name.trim(), q, p, out.size))
        }
        return out
    }

    private fun parseDecimal(raw: String): Double? =
        raw.replace(",", ".").replace(" ", "").trim().toDoubleOrNull()
}

class FormViewModelFactory(
    private val repository: InvoiceRepository,
    private val editId: Long?
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        FormViewModel(repository, editId) as T
}
