package com.example.kelolabs.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "mutasi_kasbon",
    foreignKeys = [
        ForeignKey(
            entity = NasabahEntity::class,
            parentColumns = ["id"],
            childColumns = ["nasabahId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = PembagianTahunanEntity::class,
            parentColumns = ["id"],
            childColumns = ["pembagianId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("nasabahId"),
        Index("pembagianId"),
        Index(value = ["nasabahId", "tanggal"])
    ]
)
data class MutasiKasbonEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nasabahId: Long,
    val tanggal: Long,
    val jenis: String, // PINJAM | BAYAR_TUNAI | POTONG_PEMBAGIAN
    val nominal: Long,
    val pembagianId: Long? = null,
    val catatan: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
