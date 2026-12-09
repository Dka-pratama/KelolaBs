package com.example.kelolabs.domain.usecase

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.example.kelolabs.data.local.BankSampahDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BackupManager(
    private val context: Context,
    private val database: BankSampahDatabase
) {

    private val dbFile: File
        get() = context.getDatabasePath("bank_sampah.db")

    private val backupDir: File
        get() = File(context.getExternalFilesDir(null), "backup").apply { mkdirs() }

    fun adaBackup(): Boolean = daftarBackup(PREFIX_BACKUP).isNotEmpty()

    // Salin file database setelah WAL di-checkpoint, supaya hasil backup konsisten.
    suspend fun backup(): Long = withContext(Dispatchers.IO) {
        checkpoint()
        val target = File(backupDir, "$PREFIX_BACKUP${stempel()}.db")
        dbFile.copyTo(target, overwrite = true)
        rotasi(PREFIX_BACKUP, SIMPAN_BACKUP)
        target.lastModified()
    }

    // Ekspor ke lokasi pilihan pengguna (Downloads/Drive) lewat SAF.
    suspend fun ekspor(uri: Uri) = withContext(Dispatchers.IO) {
        checkpoint()
        context.contentResolver.openOutputStream(uri)?.use { out ->
            dbFile.inputStream().use { it.copyTo(out) }
        } ?: throw Exception("Tidak bisa menulis ke lokasi yang dipilih")
    }

    // Restore dari backup lokal terbaru.
    suspend fun restore() = withContext(Dispatchers.IO) {
        val source = daftarBackup(PREFIX_BACKUP).firstOrNull()
            ?: throw Exception("Belum ada file backup")
        restoreDariFile(source)
    }

    // Restore dari file yang dipilih pengguna (SAF).
    suspend fun restoreDari(uri: Uri) = withContext(Dispatchers.IO) {
        val temp = File(context.cacheDir, "restore_${stempel()}.db")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                temp.outputStream().use { input.copyTo(it) }
            } ?: throw Exception("Tidak bisa membaca file yang dipilih")
            restoreDariFile(temp)
        } finally {
            temp.delete()
        }
    }

    // Database harus ditutup sebelum file ditimpa; pemanggil wajib restart proses.
    private fun restoreDariFile(source: File) {
        validasi(source)
        // Cadangan pengaman supaya restore yang salah tekan masih bisa dibalik.
        checkpoint()
        dbFile.copyTo(File(backupDir, "$PREFIX_PENGAMAN${stempel()}.db"), overwrite = true)
        rotasi(PREFIX_PENGAMAN, SIMPAN_PENGAMAN)
        database.close()
        // RCTM (replace): salin ke file sementara di folder yang sama lalu rename.
        // Rename di SQLite adalah operasi atomik, jadi DB tidak bisa setengah tertimpa.
        val temp = File(dbFile.parentFile, "restore_${stempel()}.tmp")
        source.copyTo(temp, overwrite = true)
        File(dbFile.path + "-wal").delete()
        File(dbFile.path + "-shm").delete()
        temp.renameTo(dbFile)
        if (!dbFile.exists()) throw Exception("Restore gagal: file tidak bisa dituliskan")
    }

    private fun validasi(file: File) {
        val db = try {
            SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
        } catch (e: Exception) {
            throw Exception("File bukan database yang valid")
        }
        try {
            val hasil = db.rawQuery("PRAGMA integrity_check", null).use {
                if (it.moveToFirst()) it.getString(0) else null
            }
            if (hasil != "ok") throw Exception("File backup rusak")
            val versiTerbaru = database.openHelper.readableDatabase.version
            if (db.version !in 1..versiTerbaru)
                throw Exception("Versi file backup (v${db.version}) tidak didukung")
        } finally {
            db.close()
        }
    }

    private fun checkpoint() {
        database.openHelper.writableDatabase
            .query("PRAGMA wal_checkpoint(FULL)")
            .close()
    }

    // Simpan hanya N file terbaru per jenis supaya folder tidak membengkak.
    private fun rotasi(prefix: String, simpan: Int) {
        daftarBackup(prefix).drop(simpan).forEach { it.delete() }
    }

    private fun daftarBackup(prefix: String): List<File> =
        backupDir.listFiles { f ->
            f.isFile && f.name.startsWith(prefix) && f.extension == "db"
        }?.sortedByDescending { it.lastModified() } ?: emptyList()

    private fun stempel() =
        SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())

    private companion object {
        const val PREFIX_BACKUP = "kelolabs-"
        const val PREFIX_PENGAMAN = "sebelum_restore-"
        const val SIMPAN_BACKUP = 5
        const val SIMPAN_PENGAMAN = 3
    }
}
