package com.vesta.app.data.model

import com.vesta.app.data.entity.Invoice
import com.vesta.app.data.entity.InvoiceProduct

/* Factura + sus líneas de producto, para pantalla detalle */
data class InvoiceWithProducts(
    val invoice: Invoice,
    val products: List<InvoiceProduct>
)
