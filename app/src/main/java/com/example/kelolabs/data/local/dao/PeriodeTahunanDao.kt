package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import com.example.kelolabs.data.entity.PeriodeTahunanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PeriodeTahunanDao {

    @Insert
    suspend fun insert(periode: PeriodeTahunanEntity): Long

    @Update
    suspend fun update(periode: PeriodeTahunanEntity)

    @Query("SELECT * FROM periode_tahunan ORDER BY tahun DESC")
    fun getAll(): Flow<List<PeriodeTahunanEntity>>

    @Query("SELECT * FROM periode_tahunan WHERE tahun = :tahun")
    suspend fun getByTahun(tahun: Int): PeriodeTahunanEntity?

    @Query("UPDATE periode_tahunan SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("SELECT * FROM periode_tahunan WHERE id = :id")
    suspend fun getById(id: Long): PeriodeTahunanEntity?

}