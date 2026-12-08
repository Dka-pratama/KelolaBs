package com.example.kelolabs.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.ForeignKey

@Entity(
    tableName = "alokasi_penjualan",
    foreignKeys = [
        ForeignKey(
            entity = DetailPenjualanBsbEntity::class,
            parentColumns = ["id"],
            childColumns = ["detailPenjualanId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = DetailSetoranEntity::class,
            parentColumns = ["id"],
            childColumns = ["detailSetoranId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = NasabahEntity::class,
            parentColumns = ["id"],
            childColumns = ["nasabahId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("detailPenjualanId"),
        Index("detailSetoranId"),
        Index("nasabahId")
    ]
)
data class AlokasiPenjualanEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val detailPenjualanId: Long,
    val detailSetoranId: Long,
    val nasabahId: Long,
    val berat: Long,
    val nilaiRupiah: Long
)