package com.example.kelolabs.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.kelolabs.data.entity.*
import com.example.kelolabs.data.local.dao.*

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
    version = 1,
    exportSchema = false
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

        fun getInstance(context: Context): BankSampahDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BankSampahDatabase::class.java,
                    "bank_sampah.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}