package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import androidx.room.Transaction
import com.example.kelolabs.data.entity.PenjualanBsbEntity
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import kotlinx.coroutines.flow.Flow

@Dao
interface PenjualanBsbDao {

    @Insert
    suspend fun insert(penjualan: PenjualanBsbEntity): Long

    @Update
    suspend fun update(penjualan: PenjualanBsbEntity)

    @Query("SELECT * FROM penjualan_bsb ORDER BY tanggal DESC")
    fun getAll(): Flow<List<PenjualanBsbEntity>>

    @Query("SELECT * FROM penjualan_bsb WHERE id = :id")
    suspend fun getById(id: Long): PenjualanBsbEntity?

    @Transaction
    @Query("SELECT * FROM penjualan_bsb WHERE id = :id")
    suspend fun getPenjualanDenganDetail(id: Long): PenjualanDenganDetail?

    @Transaction
    @Query("SELECT * FROM penjualan_bsb ORDER BY tanggal DESC")
    fun getAllDenganDetail(): Flow<List<PenjualanDenganDetail>>

    @Query("UPDATE penjualan_bsb SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("SELECT COALESCE(SUM(totalPenjualan), 0) FROM penjualan_bsb WHERE status = 'COMPLETED'")
    suspend fun getTotalPenjualan(): Long

    // Total penjualan dalam satu tahun (untuk pembagian tahunan)
    @Query("""
        SELECT SUM(totalPenjualan) FROM penjualan_bsb 
        WHERE status = 'COMPLETED'
        AND strftime('%Y', datetime(tanggal / 1000, 'unixepoch', 'localtime')) = :tahun
    """)
    suspend fun getTotalPenjualanTahunan(tahun: String): Long?

    // Tahun yang punya penjualan selesai — untuk pilihan tahun di layar pembagian.
    @Query("""
        SELECT DISTINCT strftime('%Y', datetime(tanggal / 1000, 'unixepoch', 'localtime'))
        FROM penjualan_bsb
        WHERE status = 'COMPLETED'
        ORDER BY 1 DESC
    """)
    suspend fun getTahunPenjualan(): List<String>
}