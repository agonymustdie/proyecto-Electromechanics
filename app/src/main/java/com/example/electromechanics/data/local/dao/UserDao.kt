package com.example.electromechanics.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.electromechanics.data.local.entity.UserEntity

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun registerUser(user: UserEntity)

    @Query("""
    SELECT * FROM users
    WHERE UPPER(
        REPLACE(REPLACE(REPLACE(TRIM(rut), '.', ''), '-', ''), ' ', '')
    ) = UPPER(
        REPLACE(REPLACE(REPLACE(TRIM(:rut), '.', ''), '-', ''), ' ', '')
    )
    ORDER BY CASE WHEN rut = :rut THEN 0 ELSE 1 END, id ASC
    LIMIT 1
""")
    suspend fun getUserByRut(rut: String): UserEntity?
}

