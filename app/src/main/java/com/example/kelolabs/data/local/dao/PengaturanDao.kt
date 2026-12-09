package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Update
import androidx.room.Query
import com.example.kelolabs.data.entity.PengaturanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PengaturanDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pengaturan: PengaturanEntity)

    @Update
    suspend fun update(pengaturan: PengaturanEntity)

    @Query("SELECT * FROM pengaturan WHERE id = 1")
    suspend fun get(): PengaturanEntity?

    @Query("SELECT * FROM pengaturan WHERE id = 1")
    fun observe(): Flow<PengaturanEntity?>

    @Query("UPDATE pengaturan SET themeMode = :mode WHERE id = 1")
    suspend fun updateTheme(mode: String)

    @Query("UPDATE pengaturan SET persentasePengelola = :persen WHERE id = 1")
    suspend fun updatePersentase(persen: Int)
}
