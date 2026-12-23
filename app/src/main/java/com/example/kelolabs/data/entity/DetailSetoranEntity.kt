package com.example.kelolabs.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "detail_setoran",
    foreignKeys = [
        ForeignKey(
            entity = SesiSetoranEntity::class,
            parentColumns = ["id"],
            childColumns = ["sesiId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = NasabahEntity::class,
            parentColumns = ["id"],
            childColumns = ["nasabahId"],
            onDelete = ForeignKey.RESTRICT
        ),
        ForeignKey(
            entity = KategoriSampahEntity::class,
            parentColumns = ["id"],
            childColumns = ["kategoriId"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index("sesiId"),
        Index("nasabahId"),
        Index("kategoriId")
    ]
)
data class DetailSetoranEntity (
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sesiId: Long,
    val nasabahId: Long,
    val kategoriId: Long,
    val beratGram: Long,
    val sisaBeratGram: Long,
    val status: String = "AVAILABLE",
    val createdAt: Long = System.currentTimeMillis()
)