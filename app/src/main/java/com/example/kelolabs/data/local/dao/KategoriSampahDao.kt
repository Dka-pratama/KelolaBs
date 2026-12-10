package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.kelolabs.data.entity.KategoriSampahEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KategoriSampahDao {
    @Insert
    suspend fun insert(kategori: KategoriSampahEntity): Long

    @Update
    suspend fun update(kategori: KategoriSampahEntity)

    @Query("SELECT * FROM kategori_sampah WHERE isActive = 1 ORDER BY namaKategori ASC")
    fun getAllAktif(): Flow<List<KategoriSampahEntity>>

    @Query("SELECT * FROM kategori_sampah ORDER BY namaKategori ASC")
    fun getAll(): Flow<List<KategoriSampahEntity>>

    @Query("SELECT * FROM kategori_sampah WHERE id = :id")
    suspend fun getById(id: Long): KategoriSampahEntity?

    @Query("UPDATE kategori_sampah SET isActive = 0 WHERE id= :id ")
    suspend fun nonaktifkan(id: Long)

    @Query("UPDATE kategori_sampah SET hargaPerKg = :harga WHERE id = :id")
    suspend fun updateHarga(id: Long, harga: Long)

}