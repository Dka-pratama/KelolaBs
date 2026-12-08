package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.kelolabs.data.entity.NasabahEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NasabahDao {
    @Insert
    suspend fun insert(nasabah: NasabahEntity): Long

    @Update
    suspend fun update(nasabah: NasabahEntity)

    //    Ambil semua yg aktif, urutkan a-z
    @Query("SELECT * FROM nasabah WHERE isActive = 1 ORDER BY nama ASC")
    fun getAllAktif(): Flow<List<NasabahEntity>>

    //    Ambil semua (termasuk non-aktif) untuk laporan
    @Query("SELECT * FROM nasabah ORDER BY nama ASC")
    fun getAll(): Flow<List<NasabahEntity>>

//    Cari berdasarkan nama
    @Query("SELECT * FROM nasabah WHERE nama LIKE '%' || :keyword || '%' AND isActive = 1")
    fun cari(keyword: String): Flow<List<NasabahEntity>>

//    Ambil 1 nasabah berdasarkan id
    @Query("SELECT * FROM nasabah WHERE id = :id")
    suspend fun getById(id: Long): NasabahEntity?

//    soft delete
    @Query("UPDATE nasabah SET isActive = 0 WHERE id = :id")
    fun nonaktifkan(id: Long)

    @Query("SELECT * FROM nasabah WHERE isActive = 1")
    suspend fun getAllOnce(): List<NasabahEntity>
}