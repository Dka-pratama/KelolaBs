package com.example.kelolabs.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class PenjualanDenganDetail(

    @Embedded
    val penjualan: PenjualanBsbEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "penjualanId"
    )
    val details: List<DetailPenjualanBsbEntity>
)