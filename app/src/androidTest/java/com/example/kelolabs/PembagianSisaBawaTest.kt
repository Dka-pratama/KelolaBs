package com.example.kelolabs

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kelolabs.data.entity.PembagianTahunanEntity
import com.example.kelolabs.data.local.BankSampahDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PembagianSisaBawaTest {

    @Test
    fun sisaTahunLaluIkutDiambilDanKembaliSaatBatal() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            BankSampahDatabase::class.java
        ).allowMainThreadQueries().build()

        // Fokus uji rantai sisa bawa, bukan foreign key.
        db.openHelper.writableDatabase.execSQL("PRAGMA foreign_keys=OFF")
        val sql = db.openHelper.writableDatabase
        sql.execSQL("INSERT INTO periode_tahunan (id, tahun, totalGross, bagianPengelola, bagianNasabah, status) VALUES (1, 2025, 0, 0, 0, 'CLOSED')")
        sql.execSQL("INSERT INTO periode_tahunan (id, tahun, totalGross, bagianPengelola, bagianNasabah, status) VALUES (2, 2026, 0, 0, 0, 'READY')")

        val dao = db.pembagianTahunanDao()
        val tahunLalu = dao.insert(
            PembagianTahunanEntity(
                periodeId = 1, nasabahId = 1, totalKontribusi = 1000,
                jumlahDiterima = 2_500_891, jumlahDiambil = 2_500_000,
                sisaBawa = 891, statusPembayaran = "PAID", tanggalPembayaran = 1
            )
        )
        val tahunIni = dao.insert(
            PembagianTahunanEntity(
                periodeId = 2, nasabahId = 1, totalKontribusi = 1000,
                jumlahDiterima = 1_000_000
            )
        )

        // Hak tahun ini 1.000.000 + sisa 891; ambil 1.000.500 → sisa 391.
        dao.bayarDenganSisaBawa(tahunIni, 2, 1_000_500)
        assertEquals(1_000_500L, dao.getById(tahunIni)!!.jumlahDiambil)
        assertEquals(391L, dao.getById(tahunIni)!!.sisaBawa)
        assertEquals(391L, dao.observeSisaBawaTotal(1).first())
        assertEquals(891L, dao.getById(tahunLalu)!!.sisaBawa)

        // Batal: baris 2026 UNPAID, sisa 891 dari 2025 aktif lagi.
        dao.updateStatusBelumBayar(tahunIni)
        assertEquals("UNPAID", dao.getById(tahunIni)!!.statusPembayaran)
        assertEquals(891L, dao.observeSisaBawaTotal(1).first())

        db.close()
    }
}
