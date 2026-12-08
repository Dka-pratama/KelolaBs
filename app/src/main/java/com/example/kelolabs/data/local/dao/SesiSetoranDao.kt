package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.kelolabs.data.entity.SesiDenganDetail
import com.example.kelolabs.data.entity.SesiSetoranEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SesiSetoranDao {
    @Insert
    suspend fun insert(sesi: SesiSetoranEntity): Long

    @Update
    suspend fun update(sesi: SesiSetoranEntity)

    @Query("SELECT * FROM sesi_setoran ORDER BY tanggal DESC")
    fun getAll(): Flow<List<SesiSetoranEntity>>

    @Query("SELECT * FROM sesi_setoran WHERE id = :id ORDER BY tanggal DESC")
    fun getById(id: Long): SesiSetoranEntity?

    @Transaction
    @Query("SELECT * FROM sesi_setoran WHERE id = :id")
    suspend fun getSesiDenganDetail(id: Long): SesiDenganDetail?

    @Query("UPDATE sesi_setoran SET status = :status WHERE id = :id")
    fun updateStatus(id: Long, status: String)


}