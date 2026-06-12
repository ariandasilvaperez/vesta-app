package com.vesta.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla principal: cada fila es un gasto/factura que ve el usuario en listas y gráficos.
@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double, // siempre en EUR en BD
    val clientName: String,
    val dueDate: String, // ISO yyyy-MM-dd, es la fecha que usamos para filtros y gráficos
    val description: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
