package com.example.kelolabs.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "pembagian_tahunan",
    foreignKeys = [
        ForeignKey(
            entity = PeriodeTahunanEntity::class,
            parentColumns = ["id"],
            childColumns = ["periodeId"],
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
        Index(value = ["periodeId", "nasabahId"], unique = true),
        Index("nasabahId")
    ]
)
data class PembagianTahunanEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val periodeId: Long,
    val nasabahId: Long,
    val totalKontribusi: Long,
    val jumlahDiterima: Long,
    val jumlahDiambil: Long = 0L,
    val sisaBawa: Long = 0L,
    val statusPembayaran: String = "UNPAID",
    val tanggalPembayaran: Long? = null,
)