# Mukti Mekar Bank Sampah Management

Aplikasi Android offline untuk mengelola **Bank Sampah**: mencatat nasabah, setoran sampah, penjualan ke BSB (Bank Sampah Bersinar), dan pembagian hasil penjualan setiap tahun.

Semua data disimpan lokal di perangkat. Tidak perlu internet, login, maupun server.

## Fitur

- **Nasabah**: tambah, edit, cari, dan nonaktifkan (soft delete, riwayat transaksi tetap aman). Data: nama, NIK, RT/RW, alamat, no. HP, status DTKS.
- **Kategori sampah**: kelola kategori beserta harga bawaan per kg.
- **Setoran**: catat setoran per nasabah dengan banyak kategori. Edit, hapus, cari berdasarkan nama, dan kelompok per tanggal. Nasabah yang sudah ditambahkan tidak muncul lagi di pilihan.
- **Stok**: rekap berat belum terjual per kategori.
- **Penjualan ke BSB**: pilih kategori, harga terisi otomatis dari harga bawaan dan bisa diubah. Harga yang dipakai saat penjualan menjadi harga bawaan berikutnya. Subtotal dan total dihitung otomatis.
- **Kontribusi nasabah**: nilai penjualan dialokasikan ke tiap nasabah sesuai berat setorannya.
- **Pembagian tahunan**: 2% untuk pengelola, 98% untuk nasabah sesuai proporsi kontribusi, dengan metode *largest remainder* agar tidak ada selisih pembulatan. Status pembayaran dicatat per nasabah.
- **Laporan**: riwayat penjualan dan data pendukung.

## Aturan Bisnis

- Berat disimpan dalam **gram** (`Long`), ditampilkan dalam **kg dengan 3 angka di belakang titik** (contoh `0.341 kg`).
- Uang disimpan sebagai **integer rupiah**. Tidak memakai `Double`/`Float`.
- Jika sebuah kategori dijual, **seluruh stok** kategori itu terjual (tidak ada penjualan sebagian).
- Satu setoran hanya bisa dialokasikan ke satu penjualan.
- Harga penjualan disimpan sebagai *snapshot*, sehingga riwayat lama tidak berubah.
- Periode tahunan ditentukan dari **tanggal penjualan**, bukan tanggal setoran.
- Periode yang sudah ditutup tidak bisa dihitung ulang atau ditambah penjualan.
- Penjualan yang dibatalkan memakai status `VOID` dan stok dikembalikan. Transaksi tidak dihapus.

## Teknologi

| Teknologi | Fungsi |
|---|---|
| Kotlin | Bahasa pemrograman |
| Jetpack Compose + Material 3 | UI |
| Room (SQLite) + KSP | Database lokal |
| ViewModel + StateFlow | State UI |
| Kotlin Coroutines + Flow | Operasi asynchronous |
| Navigation Compose | Navigasi |

## Arsitektur

MVVM dengan Repository Pattern:

```
UI (Compose) → ViewModel → Manager (UseCase) → Repository → DAO → Room / SQLite
```

Struktur paket di `com.example.kelolabs`:

```
data/
  entity/        Entity Room dan model hasil query
  local/         BankSampahDatabase dan dao/
  repository/    Repository
domain/
  usecase/       Manager (logika bisnis lintas repository)
presentation/
  components/    Komponen UI reusable
  navigation/    Routes dan NavHost
  screens/       Layar per fitur
  viewmodel/     ViewModel dan ViewModelFactory
utils/           CurrencyFormatter, WeightFormatter, DateFormatter
```

Dependensi dibuat manual lewat `KelolaBsApp` (Application class) dan `ViewModelFactory`.

## Database

Versi saat ini: **4**. Tabel utama:

`nasabah`, `kategori_sampah`, `sesi_setoran`, `detail_setoran`, `penjualan_bsb`, `detail_penjualan_bsb`, `alokasi_penjualan`, `periode_tahunan`, `pembagian_tahunan`, `pengaturan`.

Data awal (kategori sampah dan pengaturan) diisi saat database pertama kali dibuat. Perubahan skema dilakukan lewat migrasi di `BankSampahDatabase.kt`.

> Saat development, jika skema Entity berubah dan belum ada migrasinya, uninstall aplikasi dari perangkat lalu jalankan lagi.

## Menjalankan Proyek

Kebutuhan:

- Android Studio versi terbaru
- Android SDK Platform 35
- Perangkat Android 8.0 (API 26) ke atas, atau emulator

Langkah:

1. Clone repository ini lalu buka di Android Studio.
2. Tunggu Gradle sync selesai.
3. Colok HP (aktifkan **USB Debugging**) atau jalankan emulator.
4. Klik **Run**.

Build pertama bisa memakan waktu lama karena mengunduh dependensi.

## Status

Dalam pengembangan. Rencana berikutnya: backup dan restore database, serta pengujian unit untuk logika bisnis.

## Lisensi

Belum ditentukan.