package com.example.kelolabs

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kelolabs.data.local.BankSampahDatabase
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrasiDatabaseTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        BankSampahDatabase::class.java
    )

    // v3 -> v4: duplikat (periode, nasabah) dirapikan, baris PAID dipertahankan,
    // dan unique index baru harus lolos validasi skema Room.
    @Test
    fun migrasi3Ke4MenyisakanSatuBarisPerNasabah() {
        helper.createDatabase(DB, 3).apply {
            execSQL(
                "INSERT INTO nasabah (id, nama, dtks, rt, rw, createdAt, isActive) " +
                    "VALUES (1, 'Siti', 0, 1, 2, 1, 1)"
            )
            execSQL(
                "INSERT INTO periode_tahunan (id, tahun, totalGross, bagianPengelola, bagianNasabah, status) " +
                    "VALUES (1, 2026, 1000, 20, 980, 'READY')"
            )
            execSQL(
                "INSERT INTO pembagian_tahunan (id, periodeId, nasabahId, totalKontribusi, jumlahDiterima, statusPembayaran) " +
                    "VALUES (1, 1, 1, 600, 588, 'UNPAID')"
            )
            execSQL(
                "INSERT INTO pembagian_tahunan (id, periodeId, nasabahId, totalKontribusi, jumlahDiterima, statusPembayaran, tanggalPembayaran) " +
                    "VALUES (2, 1, 1, 600, 588, 'PAID', 123)"
            )
            close()
        }

        val db = helper.runMigrationsAndValidate(
            DB, 4, true, BankSampahDatabase.MIGRATION_3_4
        )

        db.query(
            "SELECT COUNT(*), MAX(statusPembayaran) FROM pembagian_tahunan"
        ).use { cursor ->
            cursor.moveToFirst()
            assertEquals(1, cursor.getInt(0))
            assertEquals("PAID", cursor.getString(1))
        }
        db.close()
    }

    private companion object {
        const val DB = "migrasi-test.db"
    }
}
