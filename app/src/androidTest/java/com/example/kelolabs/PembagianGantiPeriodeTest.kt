package com.example.kelolabs

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kelolabs.data.entity.PembagianTahunanEntity
import com.example.kelolabs.data.local.BankSampahDatabase
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PembagianGantiPeriodeTest {

    // Hitung ulang: lunas dipertahankan hanya kalau nominal tidak berubah.
    @Test
    fun statusLunasDipertahankanHanyaKalauNominalSama() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            BankSampahDatabase::class.java
        ).allowMainThreadQueries().build()

        // Fokus uji logika gantiPeriode, bukan foreign key.
        db.openHelper.writableDatabase.execSQL("PRAGMA foreign_keys=OFF")
        val dao = db.pembagianTahunanDao()

        dao.insert(
            PembagianTahunanEntity(
                periodeId = 1, nasabahId = 1, totalKontribusi = 600,
                jumlahDiterima = 588, statusPembayaran = "PAID", tanggalPembayaran = 123
            )
        )
        dao.insert(
            PembagianTahunanEntity(
                periodeId = 1, nasabahId = 2, totalKontribusi = 400,
                jumlahDiterima = 392, statusPembayaran = "PAID", tanggalPembayaran = 456
            )
        )

        dao.gantiPeriode(
            periodeId = 1,
            entities = listOf(
                PembagianTahunanEntity(periodeId = 1, nasabahId = 1, totalKontribusi = 600, jumlahDiterima = 588),
                PembagianTahunanEntity(periodeId = 1, nasabahId = 2, totalKontribusi = 400, jumlahDiterima = 300)
            )
        )

        val rows = dao.getByPeriodeOnce(1).associateBy { it.nasabahId }
        assertEquals("PAID", rows[1L]!!.statusPembayaran)
        assertEquals(123L, rows[1L]!!.tanggalPembayaran)
        assertEquals("UNPAID", rows[2L]!!.statusPembayaran)
        assertEquals(null, rows[2L]!!.tanggalPembayaran)

        db.close()
    }
}
