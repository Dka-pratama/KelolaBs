package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Update
import androidx.room.Query
import com.example.kelolabs.data.entity.PengaturanEntity

@Dao
interface PengaturanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pengaturan: PengaturanEntity)

    @Update
    suspend fun update(pengaturan: PengaturanEntity)

    @Query("SELECT * FROM pengaturan WHERE id = 1")
    suspend fun get(): PengaturanEntity?
}