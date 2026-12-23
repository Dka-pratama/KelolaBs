package com.example.kelolabs

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kelolabs.data.entity.DetailSetoranEntity
import com.example.kelolabs.data.entity.KategoriSampahEntity
import com.example.kelolabs.data.entity.NasabahEntity
import com.example.kelolabs.data.entity.PeriodeTahunanEntity
import com.example.kelolabs.data.entity.SesiSetoranEntity
import com.example.kelolabs.data.local.BankSampahDatabase
import com.example.kelolabs.data.repository.KategoriPenjualan
import com.example.kelolabs.data.repository.PenjualanRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Calendar

@RunWith(AndroidJUnit4::class)
class PenjualanStokTest {

    @Test
    fun jualSebagianUlangLaluBatalHanyaMengembalikanGramTerjual() = runBlocking {
        val db = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            BankSampahDatabase::class.java
        ).allowMainThreadQueries().build()
        db.openHelper.writableDatabase.execSQL("PRAGMA foreign_keys=OFF")

        val tahun = Calendar.getInstance().get(Calendar.YEAR)
        db.periodeTahunanDao().insert(
            PeriodeTahunanEntity(tahun = tahun, totalGross = 0, bagianPengelola = 0, bagianNasabah = 0)
        )
        val a = db.nasabahDao().insert(NasabahEntity(nama = "A", nik = "1", rt = 1, rw = 1))
        val b = db.nasabahDao().insert(NasabahEntity(nama = "B", nik = "2", rt = 1, rw = 1))
        val kategori = db.kategoriSampahDao().insert(
            KategoriSampahEntity(namaKategori = "Kardus", hargaPerKg = 1000)
        )
        val sesi = db.sesiSetoranDao().insert(SesiSetoranEntity(tanggal = System.currentTimeMillis()))
        val d1 = db.detailSetoranDao().insert(
            DetailSetoranEntity(sesiId = sesi, nasabahId = a, kategoriId = kategori, beratGram = 1000, sisaBeratGram = 1000)
        )
        val d2 = db.detailSetoranDao().insert(
            DetailSetoranEntity(sesiId = sesi, nasabahId = b, kategoriId = kategori, beratGram = 1000, sisaBeratGram = 1000)
        )

        val repo = PenjualanRepository(
            db,
            db.penjualanBsbDao(),
            db.detailPenjualanBsbDao(),
            db.alokasiPenjualanDao(),
            db.detailSetoranDao(),
            db.periodeTahunanDao(),
            db.kategoriSampahDao()
        )
        val sekarang = System.currentTimeMillis()
        val jualanPertama = repo.simpanPenjualan(
            sekarang, "T-1", listOf(KategoriPenjualan(kategori, "Kardus", 1200, 1000))
        )

        assertEquals(400L, db.detailSetoranDao().getById(d1)!!.sisaBeratGram)
        assertEquals(400L, db.detailSetoranDao().getById(d2)!!.sisaBeratGram)

        val jualanKedua = repo.simpanPenjualan(
            sekarang, "T-2", listOf(KategoriPenjualan(kategori, "Kardus", 400, 2000))
        )
        assertEquals(200L, db.detailSetoranDao().getById(d1)!!.sisaBeratGram)
        assertEquals(200L, db.detailSetoranDao().getById(d2)!!.sisaBeratGram)
        assertEquals(2000L, db.kategoriSampahDao().getById(kategori)!!.hargaPerKg)

        repo.batalkanPenjualan(jualanKedua)
        assertEquals(400L, db.detailSetoranDao().getById(d1)!!.sisaBeratGram)
        assertEquals(400L, db.detailSetoranDao().getById(d2)!!.sisaBeratGram)
        assertEquals("VOID", db.penjualanBsbDao().getById(jualanKedua)!!.status)
        assertEquals("COMPLETED", db.penjualanBsbDao().getById(jualanPertama)!!.status)
        assertEquals(1200L, db.penjualanBsbDao().getTotalPenjualanTahunan(tahun.toString()))

        db.close()
    }
}
