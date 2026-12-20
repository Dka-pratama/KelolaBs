package com.example.kelolabs.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "nasabah",
    indices = [Index(value = ["nik"], unique = true)]
)
data class NasabahEntity (
    @PrimaryKey(autoGenerate = true )
    val id: Long = 0,
    val nama: String,
    val nik: String? = null,
    val dtks: Boolean = false,
    val rt: Int,
    val rw: Int,
    val alamat: String? = null,
    val noHp: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
)