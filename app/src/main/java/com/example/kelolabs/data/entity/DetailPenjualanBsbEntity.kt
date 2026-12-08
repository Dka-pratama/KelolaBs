package com.example.kelolabs.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import androidx.room.ForeignKey

@Entity(
    tableName = "detail_penjualan_bsb",
    foreignKeys = [
        ForeignKey(
            entity = PenjualanBsbEntity:: class,
            parentColumns = ["id"],
            childColumns = ["penjualanId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = KategoriSampahEntity:: class,
            parentColumns = ["id"],
            childColumns = ["kategoriId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("penjualanId"),
        Index("kategoriId")
    ]
)
data class DetailPenjualanBsbEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val penjualanId: Long,
    val kategoriId: Long,
    val namaKategoriSnapshot: String,
    val totalBerat: Long,
    val hargaPerKg: Long,
    val subtotal: Long
)