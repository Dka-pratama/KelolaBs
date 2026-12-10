package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.DetailSetoranEntity
import com.example.kelolabs.data.entity.RekapBeratKategori
import kotlinx.coroutines.flow.Flow

@Dao
interface DetailSetoranDao {

    @Insert
    suspend fun insert(detail: DetailSetoranEntity): Long

    @Update
    suspend fun update(detail: DetailSetoranEntity)

    @Query("DELETE FROM detail_setoran WHERE id= :id ")
    suspend fun delete(id: Long)

    @Query("SELECT * FROM detail_setoran WHERE sesiId = :sesiId")
    suspend fun getBySesiOnce(sesiId: Long): List<DetailSetoranEntity>

    @Query("SELECT * FROM detail_setoran WHERE id = :id")
    suspend fun getById(id: Long): DetailSetoranEntity?

    @Transaction
    @Query("SELECT * FROM detail_setoran WHERE sesiId = :sesiId")
    fun getBySesi(sesiId: Long): Flow<List<DetailSetoranDenganInfo>>

    @Transaction
    @Query("SELECT * FROM detail_setoran WHERE nasabahId= :nasabahId ORDER BY createdAt DESC")
    fun getByNasabah(nasabahId: Long): Flow<List<DetailSetoranDenganInfo>>

    @Transaction
    @Query("SELECT * FROM detail_setoran WHERE status = 'AVAILABLE'")
    fun getStokAvailable(): Flow<List<DetailSetoranDenganInfo>>

    @Transaction
    @Query("SELECT * FROM detail_setoran ORDER BY createdAt DESC")
    fun getAllDenganInfo(): Flow<List<DetailSetoranDenganInfo>>

    @Query(
        """
            SELECT kategoriId, SUM(beratGram) as totalBerat
            FROM detail_setoran
            WHERE status = 'AVAILABLE'
            GROUP BY kategoriId
        """
    )
    fun getRekapBeratPerKategori(): Flow<List<RekapBeratKategori>>

    @Query("UPDATE detail_setoran SET status = 'SOLD' WHERE id = :id")
    suspend fun updateStatusSold(id: Long)

    // Kembalikan stok saat penjualan dibatalkan.
    @Query("""
        UPDATE detail_setoran
        SET status = 'AVAILABLE'
        WHERE id IN (
            SELECT ap.detailSetoranId
            FROM alokasi_penjualan ap
            JOIN detail_penjualan_bsb dpb ON ap.detailPenjualanId = dpb.id
            WHERE dpb.penjualanId = :penjualanId
        )
    """)
    suspend fun updateStatusAvailableByPenjualan(penjualanId: Long)

    @Query("DELETE FROM detail_setoran WHERE sesiId = :sesiId AND nasabahId = :nasabahId AND status = 'AVAILABLE'")
    suspend fun hapusByNasabahDiSesi(sesiId: Long, nasabahId: Long): Int

}