package com.vesta.app.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla clave-valor para prefs (objetivo mensual, idioma, color marca...)
@Entity(tableName = "settings")
data class Settings(
    @PrimaryKey
    val key: String,
    val value: String
)
