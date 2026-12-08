package com.example.kelolabs.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class AlokasiDenganInfo(

    @Embedded
    val alokasi: AlokasiPenjualanEntity,

    @Relation(
        parentColumn = "nasabahId",
        entityColumn = "id"
    )
    val nasabah: NasabahEntity,

    @Relation(
        parentColumn = "detailSetoranId",
        entityColumn = "id"
    )
    val detailSetoran: DetailSetoranEntity
)