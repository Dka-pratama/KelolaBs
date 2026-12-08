package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import androidx.room.Transaction
import com.example.kelolabs.data.entity.PembagianTahunanEntity
import com.example.kelolabs.data.entity.PembagianDenganNasabah
import kotlinx.coroutines.flow.Flow

@Dao
interface PembagianTahunanDao {

    @Insert
    suspend fun insert(pembagian: PembagianTahunanEntity): Long

    @Insert
    suspend fun insertAll(pembagianList: List<PembagianTahunanEntity>)

    @Update
    suspend fun update(pembagian: PembagianTahunanEntity)

    @Transaction
    @Query("SELECT * FROM pembagian_tahunan WHERE periodeId = :periodeId")
    fun getByPeriode(periodeId: Long): Flow<List<PembagianDenganNasabah>>

    @Transaction
    @Query("SELECT * FROM pembagian_tahunan WHERE nasabahId = :nasabahId")
    fun getByNasabah(nasabahId: Long): Flow<List<PembagianDenganNasabah>>

    @Query("""
        UPDATE pembagian_tahunan 
        SET statusPembayaran = 'PAID', tanggalPembayaran = :tanggal 
        WHERE id = :id
    """)
    suspend fun updateStatusBayar(id: Long, tanggal: Long)
}