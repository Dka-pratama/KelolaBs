package com.example.kelolabs.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class MutasiKasbonDenganNasabah(
    @Embedded
    val mutasi: MutasiKasbonEntity,

    @Relation(
        parentColumn = "nasabahId",
        entityColumn = "id"
    )
    val nasabah: NasabahEntity
)
