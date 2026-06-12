package com.vesta.app.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "invoice_products",
    foreignKeys = [
        ForeignKey(
            entity = Invoice::class,
            parentColumns = ["id"],
            childColumns = ["invoiceId"],
            onDelete = ForeignKey.CASCADE // si borras la factura, se van las líneas solas
        )
    ],
    indices = [Index("invoiceId")]
)
data class InvoiceProduct(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val invoiceId: Long,
    val name: String,
    val quantity: Double,
    val unitPrice: Double,
    val sortOrder: Int = 0 // orden en pantalla, no confundir con id
) {
    fun lineTotal(): Double = quantity * unitPrice
}
