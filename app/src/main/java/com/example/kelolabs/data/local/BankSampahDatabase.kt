package com.example.kelolabs.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.kelolabs.data.entity.*
import com.example.kelolabs.data.local.dao.*

val KATEGORI_SEED = listOf(
    "Tembaga" to 35000L,
    "Logam / Alumunium" to 9000L,
    "Minyak Jelantah" to 3000L,
    "Logam / Besi" to 3000L,
    "Gelas Plastik Bersih" to 3500L,
    "Gelas Plastik Kotor" to 2500L,
    "Botol Mineral Bersih / 1-PET" to 8200L,
    "Kardus" to 1800L,
    "Koran" to 2500L,
    "Arsip" to 800L,
    "Botol Kaca" to 1000L,
    "Duplek / Tetrapack" to 1200L,
    "Plastik Kemasan / 5-PP" to 4000L,
    "Plastik Keras / LDPE" to 2900L
)

@Database(
    entities = [
        NasabahEntity::class,
        KategoriSampahEntity::class,
        SesiSetoranEntity::class,
        DetailSetoranEntity::class,
        PenjualanBsbEntity::class,
        DetailPenjualanBsbEntity::class,
        AlokasiPenjualanEntity::class,
        PeriodeTahunanEntity::class,
        PembagianTahunanEntity::class,
        PengaturanEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class BankSampahDatabase : RoomDatabase() {

    abstract fun nasabahDao(): NasabahDao
    abstract fun kategoriSampahDao(): KategoriSampahDao
    abstract fun sesiSetoranDao(): SesiSetoranDao
    abstract fun detailSetoranDao(): DetailSetoranDao
    abstract fun penjualanBsbDao(): PenjualanBsbDao
    abstract fun detailPenjualanBsbDao(): DetailPenjualanBsbDao
    abstract fun alokasiPenjualanDao(): AlokasiPenjualanDao
    abstract fun periodeTahunanDao(): PeriodeTahunanDao
    abstract fun pembagianTahunanDao(): PembagianTahunanDao
    abstract fun pengaturanDao(): PengaturanDao

    companion object {
        @Volatile
        private var INSTANCE: BankSampahDatabase? = null

        // v2: tambah noHp, themeMode, lastBackupAt di tabel pengaturan.
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pengaturan ADD COLUMN noHp TEXT")
                db.execSQL("ALTER TABLE pengaturan ADD COLUMN themeMode TEXT NOT NULL DEFAULT 'SISTEM'")
                db.execSQL("ALTER TABLE pengaturan ADD COLUMN lastBackupAt INTEGER")
            }
        }

        // v3: tambah hargaPerKg di tabel kategori_sampah.
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE kategori_sampah ADD COLUMN hargaPerKg INTEGER NOT NULL DEFAULT 0")
            }
        }

        // v4: satu baris pembagian per (periodeId, nasabahId).
        // Duplikat lama dirapikan dulu; baris PAID dipertahankan bila ada.
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    DELETE FROM pembagian_tahunan WHERE id NOT IN (
                        SELECT p1.id FROM pembagian_tahunan p1
                        WHERE p1.id = (
                            SELECT p2.id FROM pembagian_tahunan p2
                            WHERE p2.periodeId = p1.periodeId AND p2.nasabahId = p1.nasabahId
                            ORDER BY CASE p2.statusPembayaran WHEN 'PAID' THEN 0 ELSE 1 END, p2.id DESC
                            LIMIT 1
                        )
                    )
                    """.trimIndent()
                )
                db.execSQL("DROP INDEX IF EXISTS index_pembagian_tahunan_periodeId")
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS " +
                            "index_pembagian_tahunan_periodeId_nasabahId " +
                            "ON pembagian_tahunan (periodeId, nasabahId)"
                )
            }
        }

        fun getInstance(context: Context): BankSampahDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BankSampahDatabase::class.java,
                    "bank_sampah.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .addCallback(object : RoomDatabase.Callback() {
                        // Seed hanya untuk instalasi baru (DB dibuat).
                        // Room sudah menjalankan onCreate di dalam transaksi,
                        // jadi JANGAN pakai beginTransaction/endTransaction di sini.
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)

                            for ((nama, harga) in KATEGORI_SEED) {
                                db.execSQL(
                                    "INSERT INTO kategori_sampah (namaKategori, hargaPerKg, satuan, isActive, createdAt) VALUES (?, ?, 'kg', 1, ?)",
                                    arrayOf(nama, harga, System.currentTimeMillis())
                                )
                            }

                            val pengaturan = PengaturanEntity()
                            db.execSQL(
                                "INSERT INTO pengaturan (id, namaBankSampah, alamat, persentasePengelola, themeMode, createdAt) VALUES (1, ?, ?, 2, 'SISTEM', ?)",
                                arrayOf(pengaturan.namaBankSampah, pengaturan.alamat, pengaturan.createdAt)
                            )
                        }
                    })
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}