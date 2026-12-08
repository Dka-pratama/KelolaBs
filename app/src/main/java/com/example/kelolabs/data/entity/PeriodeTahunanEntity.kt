package com.example.kelolabs.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "periode_tahunan")
data class PeriodeTahunanEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tahun: Int,
    val totalGross: Long,
    val bagianPengelola: Long,
    val bagianNasabah: Long,
    val status: String = "OPEN",
    val tanggalPenutupan: Long? = null
)