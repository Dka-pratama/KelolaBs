package com.example.kelolabs.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pengaturan")
data class PengaturanEntity (
    @PrimaryKey
    val id: Long = 1,
    val namaBankSampah: String = "Bank Sampah",
    val alamat: String? = null,
    val namaPengelola: String? = null,
    val persentasePengelola: Int = 2,
    val createdAt: Long = System.currentTimeMillis()
)