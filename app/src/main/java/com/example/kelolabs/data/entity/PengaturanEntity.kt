package com.example.kelolabs.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pengaturan")
data class PengaturanEntity (
    @PrimaryKey
    val id: Long = 1,
    val namaBankSampah: String = "Mukti Mekar",
    val alamat: String? = "Jl. Raya Kopo, No 215 RT. 05, RW 06",
    val namaPengelola: String? = null,
    val noHp: String? = null,
    val persentasePengelola: Int = 10,
    @ColumnInfo(defaultValue = "SISTEM")
    val themeMode: String = "SISTEM",
    @ColumnInfo(defaultValue = "1.0")
    val skalaUkuran: Float = 1f,
    val lastBackupAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
