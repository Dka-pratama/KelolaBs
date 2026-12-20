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
        SET statusPembayaran = 'PAID', tanggalPembayaran = :tanggal,
            jumlahDiambil = :jumlahDiambil, sisaBawa = :sisaBawa
        WHERE id = :id
    """)
    suspend fun updateStatusBayar(id: Long, tanggal: Long, jumlahDiambil: Long, sisaBawa: Long)

    @Query("""
        UPDATE pembagian_tahunan
        SET statusPembayaran = 'UNPAID', tanggalPembayaran = NULL,
            jumlahDiambil = 0, sisaBawa = 0
        WHERE id = :id
    """)
    suspend fun updateStatusBelumBayar(id: Long)

    @Query("SELECT * FROM pembagian_tahunan WHERE id = :id")
    suspend fun getById(id: Long): PembagianTahunanEntity?

    @Query("SELECT * FROM pembagian_tahunan WHERE periodeId = :periodeId")
    suspend fun getByPeriodeOnce(periodeId: Long): List<PembagianTahunanEntity>

    @Query("""
        SELECT p.status FROM periode_tahunan p
        JOIN pembagian_tahunan b ON b.periodeId = p.id
        WHERE b.id = :pembagianId
    """)
    suspend fun getPeriodeStatus(pembagianId: Long): String?

    // Sisa bawa mengikuti rantai pembagian: baca sisa dari tahun PAID terakhir
    // sebelum tahun ini. Baris lama sengaja tidak diubah agar batal bayar bisa memulihkannya.
    @Query("""
        SELECT COALESCE((
            SELECT ptb.sisaBawa
            FROM pembagian_tahunan ptb
            JOIN periode_tahunan pr ON pr.id = ptb.periodeId
            WHERE ptb.nasabahId = :nasabahId
              AND ptb.statusPembayaran = 'PAID'
              AND pr.tahun < :tahun
            ORDER BY pr.tahun DESC, ptb.id DESC
            LIMIT 1
        ), 0)
    """)
    suspend fun getSisaBawaSebelumTahun(nasabahId: Long, tahun: Int): Long

    // Saldo sisa yang sedang berjalan = sisa pada baris PAID terakhir.
    @Query("""
        SELECT COALESCE((
            SELECT ptb.sisaBawa
            FROM pembagian_tahunan ptb
            JOIN periode_tahunan pr ON pr.id = ptb.periodeId
            WHERE ptb.nasabahId = :nasabahId AND ptb.statusPembayaran = 'PAID'
            ORDER BY pr.tahun DESC, ptb.id DESC
            LIMIT 1
        ), 0)
    """)
    fun observeSisaBawaTotal(nasabahId: Long): Flow<Long>

    @Query("""
        SELECT pr.tahun FROM pembagian_tahunan ptb
        JOIN periode_tahunan pr ON pr.id = ptb.periodeId
        WHERE ptb.id = :pembagianId
    """)
    suspend fun getTahunPembagian(pembagianId: Long): Int?

    @Transaction
    suspend fun bayarDenganSisaBawa(id: Long, tanggal: Long, jumlahDiambil: Long) {
        val row = getById(id) ?: throw Exception("Pembagian tidak ditemukan")
        val tahun = getTahunPembagian(id) ?: throw Exception("Periode tidak ditemukan")
        val total = row.jumlahDiterima + getSisaBawaSebelumTahun(row.nasabahId, tahun)
        if (jumlahDiambil < 0L) throw Exception("Jumlah diambil tidak boleh negatif")
        if (jumlahDiambil > total) throw Exception("Jumlah diambil melebihi hak nasabah")
        updateStatusBayar(id, tanggal, jumlahDiambil, total - jumlahDiambil)
    }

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
                            tanggalPembayaran = a.tanggalPembayaran,
                            jumlahDiambil = a.jumlahDiambil,
                            sisaBawa = a.sisaBawa
                        )
                    } ?: baru
            }
        )
    }

    @Query("""
        SELECT COALESCE((
            SELECT ptb.sisaBawa
            FROM pembagian_tahunan ptb
            JOIN periode_tahunan pr ON pr.id = ptb.periodeId
            WHERE ptb.nasabahId = :nasabahId AND ptb.statusPembayaran = 'PAID'
            ORDER BY pr.tahun DESC, ptb.id DESC
            LIMIT 1
        ), 0)
    """)
    suspend fun getSisaBawaTotalOnce(nasabahId: Long): Long
}