package com.example.electromechanics.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val rut: String,
    val password: String,

    @ColumnInfo(defaultValue = "'EMPLEADO'")
    val rol: String = "EMPLEADO"
)
