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

    //    Ambil semua, aktif dulu lalu nonaktif, masing-masing a-z
    @Query("SELECT * FROM nasabah ORDER BY isActive DESC, nama ASC")
    fun getAll(): Flow<List<NasabahEntity>>

//    Cari berdasarkan nama atau ID (termasuk nonaktif)
    @Query("SELECT * FROM nasabah WHERE (nama LIKE '%' || :keyword || '%' OR CAST(id AS TEXT) LIKE '%' || :keyword || '%') ORDER BY isActive DESC, nama ASC")
    fun cari(keyword: String): Flow<List<NasabahEntity>>

//    Ambil 1 nasabah berdasarkan id
    @Query("SELECT * FROM nasabah WHERE id = :id")
    suspend fun getById(id: Long): NasabahEntity?

//    Pantau 1 nasabah (agar layar detail ikut ter-update setelah edit)
    @Query("SELECT * FROM nasabah WHERE id = :id")
    fun observeById(id: Long): Flow<NasabahEntity?>

//    soft delete
    @Query("UPDATE nasabah SET isActive = 0 WHERE id = :id")
    suspend fun nonaktifkan(id: Long)

    @Query("UPDATE nasabah SET isActive = 1 WHERE id = :id")
    suspend fun aktifkan(id: Long)

    @Query("SELECT * FROM nasabah WHERE isActive = 1")
    suspend fun getAllOnce(): List<NasabahEntity>

    // Termasuk nonaktif — dipakai pembagian tahunan agar kontribusi mantan nasabah tidak hangus.
    @Query("SELECT * FROM nasabah")
    suspend fun getAllTermasukNonaktif(): List<NasabahEntity>

    @Query(
        "SELECT (SELECT COUNT(*) FROM detail_setoran WHERE nasabahId = :id) + " +
            "(SELECT COUNT(*) FROM alokasi_penjualan WHERE nasabahId = :id) + " +
            "(SELECT COUNT(*) FROM pembagian_tahunan WHERE nasabahId = :id)"
    )
    suspend fun countTransaksi(id: Long): Int

    @Query("DELETE FROM nasabah WHERE id = :id")
    suspend fun deleteById(id: Long)
}