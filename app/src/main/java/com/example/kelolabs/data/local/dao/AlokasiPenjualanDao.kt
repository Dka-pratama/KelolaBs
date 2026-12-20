package com.example.kelolabs.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.kelolabs.data.entity.AlokasiPenjualanEntity
import com.example.kelolabs.data.entity.AlokasiDenganInfo
import com.example.kelolabs.data.entity.NilaiSetoran
import kotlinx.coroutines.flow.Flow

@Dao
interface AlokasiPenjualanDao {

    @Insert
    suspend fun insert(alokasi: AlokasiPenjualanEntity): Long

    @Insert
    suspend fun insertAll(alokasiList: List<AlokasiPenjualanEntity>)

    @Transaction
    @Query("SELECT * FROM alokasi_penjualan WHERE detailPenjualanId = :detailPenjualanId")
    fun getByDetailPenjualan(detailPenjualanId: Long): Flow<List<AlokasiDenganInfo>>

    @Transaction
    @Query("SELECT * FROM alokasi_penjualan WHERE nasabahId = :nasabahId")
    fun getByNasabah(nasabahId: Long): Flow<List<AlokasiDenganInfo>>

    // Total kontribusi satu nasabah dalam satu tahun
    @Query("""
        SELECT SUM(ap.nilaiRupiah) 
        FROM alokasi_penjualan ap
        JOIN detail_penjualan_bsb dpb ON ap.detailPenjualanId = dpb.id
        JOIN penjualan_bsb pb ON dpb.penjualanId = pb.id
        WHERE ap.nasabahId = :nasabahId
        AND pb.status = 'COMPLETED'
        AND strftime('%Y', datetime(pb.tanggal / 1000, 'unixepoch', 'localtime')) = :tahun
    """)
    suspend fun getTotalKontribusiNasabah(nasabahId: Long, tahun: String): Long?

    @Query("""
        SELECT COALESCE(SUM(ap.nilaiRupiah), 0)
        FROM alokasi_penjualan ap
        JOIN detail_penjualan_bsb dpb ON ap.detailPenjualanId = dpb.id
        JOIN penjualan_bsb pb ON dpb.penjualanId = pb.id
        WHERE ap.nasabahId = :nasabahId
        AND pb.status = 'COMPLETED'
        AND NOT EXISTS (
            SELECT 1 FROM pembagian_tahunan ptb
            JOIN periode_tahunan pr ON pr.id = ptb.periodeId
            WHERE ptb.nasabahId = ap.nasabahId
              AND ptb.statusPembayaran = 'PAID'
              AND pr.tahun = CAST(strftime('%Y', datetime(pb.tanggal / 1000, 'unixepoch', 'localtime')) AS INTEGER)
        )
    """)
    fun getTabunganBelumDibagi(nasabahId: Long): Flow<Long>

    @Query("""
        SELECT COALESCE(SUM(ap.nilaiRupiah), 0)
        FROM alokasi_penjualan ap
        JOIN detail_penjualan_bsb dpb ON ap.detailPenjualanId = dpb.id
        JOIN penjualan_bsb pb ON dpb.penjualanId = pb.id
        WHERE ap.nasabahId = :nasabahId
        AND pb.status = 'COMPLETED'
        AND NOT EXISTS (
            SELECT 1 FROM pembagian_tahunan ptb
            JOIN periode_tahunan pr ON pr.id = ptb.periodeId
            WHERE ptb.nasabahId = ap.nasabahId
              AND ptb.statusPembayaran = 'PAID'
              AND pr.tahun = CAST(strftime('%Y', datetime(pb.tanggal / 1000, 'unixepoch', 'localtime')) AS INTEGER)
        )
    """)
    suspend fun getTabunganBelumDibagiOnce(nasabahId: Long): Long

    @Query("""
    SELECT ap.detailSetoranId AS detailSetoranId, ap.nilaiRupiah AS nilaiRupiah
    FROM alokasi_penjualan ap
    JOIN detail_penjualan_bsb dpb ON ap.detailPenjualanId = dpb.id
    JOIN penjualan_bsb pb ON dpb.penjualanId = pb.id
    WHERE ap.nasabahId = :nasabahId
    AND pb.status = 'COMPLETED'
""")
    fun getNilaiSetoran(nasabahId: Long): Flow<List<NilaiSetoran>>
}