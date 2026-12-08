package com.example.kelolabs.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class PembagianDenganNasabah(

    @Embedded
    val pembagian: PembagianTahunanEntity,

    @Relation(
        parentColumn = "nasabahId",
        entityColumn = "id"
    )
    val nasabah: NasabahEntity
)