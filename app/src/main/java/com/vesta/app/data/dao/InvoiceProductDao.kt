package com.vesta.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.vesta.app.data.entity.InvoiceProduct

@Dao
abstract class InvoiceProductDao {

    @Query(
        "SELECT * FROM invoice_products WHERE invoiceId = :invoiceId " +
            "ORDER BY sortOrder ASC, id ASC"
    )
    abstract suspend fun getByInvoiceId(invoiceId: Long): List<InvoiceProduct>

    @Query("DELETE FROM invoice_products WHERE invoiceId = :invoiceId")
    abstract suspend fun deleteByInvoiceId(invoiceId: Long)

    @Insert
    abstract suspend fun insertAll(products: List<InvoiceProduct>)

    /**
     * Al editar factura: borramos todas las líneas viejas e insertamos las nuevas.
     * @Transaction para que no quede a medias si falla algo.
     */
    @Transaction
    open suspend fun replaceForInvoice(invoiceId: Long, products: List<InvoiceProduct>) {
        deleteByInvoiceId(invoiceId)
        if (products.isNotEmpty()) {
            insertAll(products)
        }
    }
}
