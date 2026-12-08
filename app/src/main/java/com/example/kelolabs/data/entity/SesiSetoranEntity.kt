package com.example.kelolabs.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sesi_setoran")
data class SesiSetoranEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tanggal: Long,
    val catatan: String? = null,
    val status: String = "DRAFT",
    val createdAt: Long = System.currentTimeMillis(),
)