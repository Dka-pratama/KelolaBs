package com.example.kelolabs.domain.usecase

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import androidx.core.content.FileProvider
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

    // Backup ke lokasi pilihan pengguna (Downloads/Drive) lewat SAF, format .kbs.
    suspend fun ekspor(uri: Uri) = withContext(Dispatchers.IO) {
        checkpoint()
        val temp = File(context.cacheDir, "ekspor_${stempel()}.kbs")
        try {
            salinDbKe(temp)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                temp.inputStream().use { it.copyTo(out) }
            } ?: throw Exception("Tidak bisa menulis ke lokasi yang dipilih")
        } finally {
            hapusFileDb(temp)
        }
    }

    // Buat file .kbs di cache lalu kirim ke WhatsApp (fallback: chooser).
    suspend fun kirimKeWhatsApp() = withContext(Dispatchers.IO) {
        checkpoint()
        val file = File(context.cacheDir, "KelolaBS-backup-${stempel()}.kbs")
        salinDbKe(file)
        hapusFileDbKecuali(file)
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        withContext(Dispatchers.Main) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/octet-stream"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Backup KelolaBS")
                clipData = ClipData.newRawUri("Backup KelolaBS", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(Intent(intent).setPackage("com.whatsapp"))
            } catch (e: ActivityNotFoundException) {
                context.startActivity(
                    Intent.createChooser(intent, "Kirim backup ke WhatsApp")
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    // Restore dari file .kbs yang dipilih atau dibuka dari luar aplikasi.
    suspend fun restoreDari(uri: Uri) = withContext(Dispatchers.IO) {
        val temp = File(context.cacheDir, "restore_${stempel()}.db")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                temp.outputStream().use { input.copyTo(it) }
            } ?: throw Exception("Tidak bisa membaca file yang dipilih")
            restoreDariFile(temp)
        } finally {
            hapusFileDb(temp)
        }
    }

    // Database harus ditutup sebelum file ditimpa; pemanggil wajib restart proses.
    private fun restoreDariFile(source: File) {
        validasi(source)
        // Cadangan pengaman supaya restore yang salah tekan masih bisa dibalik.
        checkpoint()
        salinDbKe(File(backupDir, "$PREFIX_PENGAMAN${stempel()}.db"))
        rotasi(PREFIX_PENGAMAN, SIMPAN_PENGAMAN)
        database.close()
        // RCTM (replace): salin ke file sementara di folder yang sama lalu rename.
        // Rename di SQLite adalah operasi atomik, jadi DB tidak bisa setengah tertimpa.
        val temp = File(dbFile.parentFile, "restore_${stempel()}.tmp")
        source.copyTo(temp, overwrite = true)
        File(dbFile.path + "-wal").delete()
        File(dbFile.path + "-shm").delete()
        if (!temp.renameTo(dbFile)) {
            temp.copyTo(dbFile, overwrite = true)
            temp.delete()
        }
        if (!dbFile.exists()) throw Exception("Restore gagal: file tidak bisa dituliskan")
    }

    // Salin lewat VACUUM INTO supaya hasil selalu 1 file DB utuh (tanpa -wal/-shm) + user_version benar.
    // Fallback ke copy file untuk SQLite lama (Android < 10, API < 29).
    private fun salinDbKe(target: File) {
        if (target.exists()) target.delete()
        File(target.path + "-wal").delete()
        File(target.path + "-shm").delete()
        try {
            val escaped = target.absolutePath.replace("'", "''")
            database.openHelper.writableDatabase.execSQL("VACUUM INTO '$escaped'")
        } catch (_: Exception) {
            checkpoint()
            if (!dbFile.exists()) throw Exception("Database tidak ditemukan")
            dbFile.copyTo(target, overwrite = true)
        }
        if (!target.exists() || target.length() == 0L) {
            throw Exception("Gagal membuat file backup")
        }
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
            val versi = db.version
            val versiTerbaru = database.openHelper.readableDatabase.version
            if (versi == 0) {
                throw Exception("File bukan backup KelolaBS (database kosong/bukan file backup aplikasi ini)")
            }
            if (versi !in 1..versiTerbaru) {
                throw Exception("Versi file backup (v$versi) tidak didukung (versi aplikasi v$versiTerbaru)")
            }
        } finally {
            db.close()
        }
    }

    private fun checkpoint() {
        database.openHelper.writableDatabase
            .query("PRAGMA wal_checkpoint(FULL)")
            .close()
    }

    // Simpan hanya N file pengaman terbaru supaya folder tidak membengkak.
    private fun rotasi(prefix: String, simpan: Int) {
        bakupLama(prefix).drop(simpan).forEach { it.delete() }
    }

    private fun bakupLama(prefix: String): List<File> =
        backupDir.listFiles { f ->
            f.isFile && f.name.startsWith(prefix) && f.extension == "db"
        }?.sortedByDescending { it.lastModified() } ?: emptyList()

    private fun hapusFileDb(file: File) {
        file.delete()
        File(file.path + "-wal").delete()
        File(file.path + "-shm").delete()
    }

    // File .kbs lama di cache dibersihkan supaya tidak menumpuk setelah dibagikan.
    private fun hapusFileDbKecuali(file: File) {
        context.cacheDir.listFiles { f ->
            f.isFile && f.name.startsWith("KelolaBS-backup-") && f.extension == "kbs" && f != file
        }?.forEach { it.delete() }
    }

    private fun stempel() =
        SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())

    private companion object {
        const val PREFIX_PENGAMAN = "sebelum_restore-"
        const val SIMPAN_PENGAMAN = 3
    }
}
