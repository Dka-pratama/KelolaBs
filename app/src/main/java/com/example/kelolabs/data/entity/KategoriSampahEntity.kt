package com.example.kelolabs.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "kategori_sampah")
data class KategoriSampahEntity (
    @PrimaryKey(autoGenerate = true)
    var id: Long = 0,
    var namaKategori: String,
    // Harga dihapus dari UI; kolom tetap ada agar skema DB v3 yang sudah terpasang tidak berubah.
    var hargaPerKg: Long = 0,
    var satuan: String = "kg",
    var isActive: Boolean = true,
    var createdAt: Long = System.currentTimeMillis()
)