package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.kelolabs.data.entity.MutasiKasbonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MutasiKasbonDao {
    @Insert
    suspend fun insert(mutasi: MutasiKasbonEntity): Long

    @Query("SELECT * FROM mutasi_kasbon WHERE nasabahId = :nasabahId ORDER BY tanggal DESC, id DESC")
    fun getByNasabah(nasabahId: Long): Flow<List<MutasiKasbonEntity>>

    @Query("""
        SELECT
            COALESCE(SUM(CASE WHEN jenis = 'PINJAM' THEN nominal ELSE 0 END), 0) -
            COALESCE(SUM(CASE WHEN jenis IN ('BAYAR_TUNAI','POTONG_PEMBAGIAN') THEN nominal ELSE 0 END), 0)
        FROM mutasi_kasbon WHERE nasabahId = :nasabahId
    """)
    fun observeSisaHutang(nasabahId: Long): Flow<Long>

    @Query("""
        SELECT
            COALESCE(SUM(CASE WHEN jenis = 'PINJAM' THEN nominal ELSE 0 END), 0) -
            COALESCE(SUM(CASE WHEN jenis IN ('BAYAR_TUNAI','POTONG_PEMBAGIAN') THEN nominal ELSE 0 END), 0)
        FROM mutasi_kasbon WHERE nasabahId = :nasabahId
    """)
    suspend fun getSisaHutangOnce(nasabahId: Long): Long

    @Query("SELECT * FROM mutasi_kasbon WHERE pembagianId = :pembagianId ORDER BY id DESC")
    fun getByPembagian(pembagianId: Long): Flow<List<MutasiKasbonEntity>>
}
