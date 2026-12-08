package com.example.kelolabs.data.entity

import androidx.room.PrimaryKey
import androidx.room.Entity

@Entity(tableName = "penjualan_bsb")
data class PenjualanBsbEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tanggal: Long = System.currentTimeMillis(),
    val nomorTransaksi: String,
    val catatan: String? = null,
    val totalPenjualan: Long,
    val status: String = "DRAFT",
)