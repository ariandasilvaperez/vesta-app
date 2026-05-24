package com.vesta.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "invoices")
data class Invoice(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val amount: Double,
    val clientName: String,
    val dueDate: String,
    val category: String? = null,
    val description: String? = null,
    val type: String = "expense", // "expense" | "income"
    val createdAt: Long = System.currentTimeMillis()
)
