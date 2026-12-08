package com.example.kelolabs.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class SesiDenganDetail(

    @Embedded
    val sesi: SesiSetoranEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "sesiId"
    )
    val details: List<DetailSetoranEntity>
)