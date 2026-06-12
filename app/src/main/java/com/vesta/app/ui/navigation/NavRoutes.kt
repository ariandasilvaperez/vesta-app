package com.vesta.app.ui.navigation

// rutas del NavHost — las que llevan {param} son plantillas, las funciones arman la URL real
object NavRoutes {
    const val Dashboard = "dashboard"
    const val Settings = "settings"
    const val Invoices = "invoices"
    const val InvoiceDetail = "invoice_detail/{invoiceId}"
    const val InvoiceForm = "invoice_form"
    const val InvoiceFormEdit = "invoice_form/{invoiceId}"

    fun invoiceDetail(id: Long) = "invoice_detail/$id"
    fun invoiceFormEdit(id: Long) = "invoice_form/$id"
}
