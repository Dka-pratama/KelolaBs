package com.example.kelolabs.data.entity

import androidx.room.Embedded
import androidx.room.Relation

data class DetailSetoranDenganInfo (
    @Embedded
    val detail: DetailSetoranEntity,

    @Relation(
        parentColumn = "nasabahId",
        entityColumn = "id"
    )
    val nasabah: NasabahEntity,

    @Relation(
        parentColumn = "kategoriId",
        entityColumn = "id"
    )
    val kategori: KategoriSampahEntity
)