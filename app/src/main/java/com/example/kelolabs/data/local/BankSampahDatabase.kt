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
        MutasiKasbonEntity::class,
        PengaturanEntity::class
    ],
    version = 8,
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
    abstract fun mutasiKasbonDao(): MutasiKasbonDao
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

        // v5: NIK teks + unik, sisa-bawa pembagian, dan ledger kasbon.
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // NIK: rebuild tabel agar tipe jadi TEXT (aman untuk awalan 0) + unique index.
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `nasabah_new` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nama` TEXT NOT NULL,
                        `nik` TEXT,
                        `dtks` INTEGER NOT NULL,
                        `rt` INTEGER NOT NULL,
                        `rw` INTEGER NOT NULL,
                        `alamat` TEXT,
                        `noHp` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO `nasabah_new` (id, nama, nik, dtks, rt, rw, alamat, noHp, createdAt, isActive)
                    SELECT id, nama, CASE WHEN nik IS NULL THEN NULL ELSE CAST(nik AS TEXT) END, dtks, rt, rw, alamat, noHp, createdAt, isActive
                    FROM `nasabah`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `nasabah`")
                db.execSQL("ALTER TABLE `nasabah_new` RENAME TO `nasabah`")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_nasabah_nik` ON `nasabah` (`nik`)")

                // Sisa ambil/bawa pembagian tahunan (#6).
                db.execSQL("ALTER TABLE `pembagian_tahunan` ADD COLUMN `jumlahDiambil` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `pembagian_tahunan` ADD COLUMN `sisaBawa` INTEGER NOT NULL DEFAULT 0")

                // Ledger kasbon (#7).
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `mutasi_kasbon` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nasabahId` INTEGER NOT NULL,
                        `tanggal` INTEGER NOT NULL,
                        `jenis` TEXT NOT NULL,
                        `nominal` INTEGER NOT NULL,
                        `pembagianId` INTEGER,
                        `catatan` TEXT,
                        `createdAt` INTEGER NOT NULL,
                        FOREIGN KEY(`nasabahId`) REFERENCES `nasabah`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT,
                        FOREIGN KEY(`pembagianId`) REFERENCES `pembagian_tahunan`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_mutasi_kasbon_nasabahId` ON `mutasi_kasbon` (`nasabahId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_mutasi_kasbon_pembagianId` ON `mutasi_kasbon` (`pembagianId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_mutasi_kasbon_nasabahId_tanggal` ON `mutasi_kasbon` (`nasabahId`, `tanggal`)")
            }
        }

        // v6: sisa stok per baris setoran, agar penjualan sebagian tidak menghilangkan stok.
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `detail_setoran` ADD COLUMN `sisaBeratGram` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE `detail_setoran` SET `sisaBeratGram` = CASE WHEN `status` = 'AVAILABLE' THEN `beratGram` ELSE 0 END")
            }
        }

        // v7: skala ukuran font & ikon di Pengaturan.
        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE pengaturan ADD COLUMN skalaUkuran REAL NOT NULL DEFAULT 1.0")
            }
        }

        // v8: persentase pengelola default 2% -> 10%.
        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("UPDATE pengaturan SET persentasePengelola = 10 WHERE persentasePengelola = 2")
            }
        }

        fun getInstance(context: Context): BankSampahDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BankSampahDatabase::class.java,
                    "bank_sampah.db"
                )
                    .addMigrations(
                        MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4,
                        MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8
                    )
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)

                            for ((nama, harga) in KATEGORI_SEED) {
                                db.execSQL(
                                    "INSERT INTO kategori_sampah (namaKategori, hargaPerKg, satuan, isActive, createdAt) VALUES (?, ?, 'kg', 1, ?)",
                                    arrayOf<Any?>(nama, harga, System.currentTimeMillis())
                                )
                            }

                            val pengaturan = PengaturanEntity()
                            db.execSQL(
                                "INSERT INTO pengaturan (id, namaBankSampah, alamat, persentasePengelola, themeMode, createdAt) VALUES (1, ?, ?, ?, 'SISTEM', ?)",
                                arrayOf<Any?>(
                                    pengaturan.namaBankSampah, pengaturan.alamat,
                                    pengaturan.persentasePengelola, pengaturan.createdAt
                                )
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