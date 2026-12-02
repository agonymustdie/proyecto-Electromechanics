package com.example.electromechanics.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.electromechanics.data.local.entity.BorradorEntity

@Dao
interface BorradorDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarBorrador(borrador: BorradorEntity)

    @Query("SELECT * FROM borradores WHERE usuarioId = :usuarioId")
    suspend fun obtenerBorrador(usuarioId: String): BorradorEntity?

    @Query("DELETE FROM borradores WHERE usuarioId = :usuarioId")
    suspend fun eliminarBorrador(usuarioId: String)
}