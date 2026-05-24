package com.vesta.app.data.model

import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.entity.InvoiceProduct

data class InvoiceWithProducts(
    val invoice: Invoice,
    val products: List<InvoiceProduct>
)
