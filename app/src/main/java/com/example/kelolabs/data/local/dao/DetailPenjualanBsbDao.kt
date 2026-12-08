package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.kelolabs.data.entity.DetailPenjualanBsbEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DetailPenjualanBsbDao {

    @Insert
    suspend fun insert(detail: DetailPenjualanBsbEntity): Long

    @Insert
    suspend fun insertAll(details: List<DetailPenjualanBsbEntity>)

    @Query("SELECT * FROM detail_penjualan_bsb WHERE penjualanId = :penjualanId")
    fun getByPenjualan(penjualanId: Long): Flow<List<DetailPenjualanBsbEntity>>

    @Query("SELECT * FROM detail_penjualan_bsb WHERE id = :id")
    suspend fun getById(id: Long): DetailPenjualanBsbEntity?
}