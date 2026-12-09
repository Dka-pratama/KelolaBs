package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Update
import androidx.room.Query
import androidx.room.Transaction
import com.example.kelolabs.data.entity.PembagianTahunanEntity
import com.example.kelolabs.data.entity.PembagianDenganNasabah
import kotlinx.coroutines.flow.Flow

@Dao
interface PembagianTahunanDao {

    @Insert
    suspend fun insert(pembagian: PembagianTahunanEntity): Long

    @Insert
    suspend fun insertAll(pembagianList: List<PembagianTahunanEntity>)

    @Update
    suspend fun update(pembagian: PembagianTahunanEntity)

    @Transaction
    @Query("SELECT * FROM pembagian_tahunan WHERE periodeId = :periodeId")
    fun getByPeriode(periodeId: Long): Flow<List<PembagianDenganNasabah>>

    @Transaction
    @Query("SELECT * FROM pembagian_tahunan WHERE nasabahId = :nasabahId")
    fun getByNasabah(nasabahId: Long): Flow<List<PembagianDenganNasabah>>

    @Query("""
        UPDATE pembagian_tahunan 
        SET statusPembayaran = 'PAID', tanggalPembayaran = :tanggal 
        WHERE id = :id
    """)
    suspend fun updateStatusBayar(id: Long, tanggal: Long)

    @Query("""
        UPDATE pembagian_tahunan
        SET statusPembayaran = 'UNPAID', tanggalPembayaran = NULL
        WHERE id = :id
    """)
    suspend fun updateStatusBelumBayar(id: Long)

    @Query("SELECT * FROM pembagian_tahunan WHERE periodeId = :periodeId")
    suspend fun getByPeriodeOnce(periodeId: Long): List<PembagianTahunanEntity>

    @Query("""
        SELECT p.status FROM periode_tahunan p
        JOIN pembagian_tahunan b ON b.periodeId = p.id
        WHERE b.id = :pembagianId
    """)
    suspend fun getPeriodeStatus(pembagianId: Long): String?

    @Query("DELETE FROM pembagian_tahunan WHERE periodeId = :periodeId")
    suspend fun hapusByPeriode(periodeId: Long)

    // Ganti isi satu periode tanpa menyisakan baris ganda per nasabah.
    // Status bayar dipertahankan hanya kalau nominalnya tidak berubah; kalau berubah,
    // lunas lama tidak valid lagi sehingga baris kembali UNPAID.
    @Transaction
    suspend fun gantiPeriode(periodeId: Long, entities: List<PembagianTahunanEntity>) {
        val lama = getByPeriodeOnce(periodeId).associateBy { it.nasabahId }
        hapusByPeriode(periodeId)
        insertAll(
            entities.map { baru ->
                lama[baru.nasabahId]
                    ?.takeIf { it.jumlahDiterima == baru.jumlahDiterima }
                    ?.let { a ->
                        baru.copy(
                            statusPembayaran = a.statusPembayaran,
                            tanggalPembayaran = a.tanggalPembayaran
                        )
                    } ?: baru
            }
        )
    }
}