package com.example.electromechanics.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "borradores")
data class BorradorEntity(
    @PrimaryKey
    val usuarioId: String,
    val titulo: String,
    val descripcion: String
)