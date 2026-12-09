package com.example.kelolabs.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.data.entity.PenjualanDenganDetail
import com.example.kelolabs.data.repository.NasabahRepository
import com.example.kelolabs.domain.usecase.LaporanManager
import com.example.kelolabs.domain.usecase.PembagianManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AktivitasTanggal(
    val label: String,
    val beratGram: Long
)

data class TransaksiTerbaru(
    val judul: String,
    val keterangan: String,
    val waktu: Long,
    val beratGram: Long,
    val nilaiRupiah: Long?,
    val isSetoran: Boolean
)

data class DashboardUiState(
    val isLoading: Boolean = true,
    val totalNasabah: Int = 0,
    val totalBeratMasukGram: Long = 0,
    val jumlahSetoran: Int = 0,
    val stokTersediaGram: Long = 0,
    val kategoriAktif: Int = 0,
    val totalPenjualan: Long = 0,
    val jumlahPenjualan: Int = 0,
    val statusPeriode: String? = null,
    val aktivitasTanggal: List<AktivitasTanggal> = emptyList(),
    val transaksiTerbaru: List<TransaksiTerbaru> = emptyList()
)

class DashboardViewModel(
    private val laporanManager: LaporanManager,
    private val pembagianManager: PembagianManager,
    private val nasabahRepository: NasabahRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeDashboard()
    }

    private fun observeDashboard() {
        val tahunIni = Calendar.getInstance().get(Calendar.YEAR)

        viewModelScope.launch {
            combine(
                nasabahRepository.getAllNasabah(),
                laporanManager.getSemuaSetoran(),
                laporanManager.getRekapBeratKategori(),
                laporanManager.getLaporanPenjualan()
            ) { nasabah, setoran, rekap, penjualan ->
                val penjualanSelesai = penjualan.filter { it.penjualan.status == "COMPLETED" }

                DashboardUiState(
                    isLoading = false,
                    totalNasabah = nasabah.size,
                    totalBeratMasukGram = setoran.sumOf { it.detail.beratGram },
                    jumlahSetoran = setoran.size,
                    stokTersediaGram = rekap.sumOf { it.totalBerat },
                    kategoriAktif = rekap.size,
                    totalPenjualan = penjualanSelesai.sumOf { it.penjualan.totalPenjualan },
                    jumlahPenjualan = penjualanSelesai.size,
                    statusPeriode = pembagianManager.getPeriodeByTahun(tahunIni)?.status,
                    aktivitasTanggal = hitungAktivitasPerTanggal(setoran),
                    transaksiTerbaru = gabungTransaksiTerbaru(setoran, penjualanSelesai)
                )
            }.collect { _uiState.value = it }
        }
    }

    // Total berat setoran per tanggal kegiatan (kegiatan 2 minggu sekali, hari Rabu).
    // Ambil 6 tanggal kegiatan terakhir.
    private fun hitungAktivitasPerTanggal(setoran: List<DetailSetoranDenganInfo>): List<AktivitasTanggal> {
        val formatLabel = SimpleDateFormat("d MMM", Locale("id", "ID"))
        val formatKunci = SimpleDateFormat("yyyy-MM-dd", Locale("id", "ID"))

        return setoran
            .groupBy { formatKunci.format(Date(it.detail.createdAt)) }
            .entries
            .sortedBy { it.key }
            .takeLast(6)
            .map { (_, list) ->
                AktivitasTanggal(
                    label = formatLabel.format(Date(list.first().detail.createdAt)),
                    beratGram = list.sumOf { it.detail.beratGram }
                )
            }
    }

    private fun gabungTransaksiTerbaru(
        setoran: List<DetailSetoranDenganInfo>,
        penjualan: List<PenjualanDenganDetail>
    ): List<TransaksiTerbaru> {
        val dariSetoran = setoran.map {
            TransaksiTerbaru(
                judul = it.nasabah.nama,
                keterangan = "Setoran • ${it.kategori.namaKategori}",
                waktu = it.detail.createdAt,
                beratGram = it.detail.beratGram,
                nilaiRupiah = null,
                isSetoran = true
            )
        }
        val dariPenjualan = penjualan.map {
            TransaksiTerbaru(
                judul = "Penjualan ke BSB Induk",
                keterangan = it.details
                    .joinToString(" & ") { detail -> detail.namaKategoriSnapshot }
                    .ifBlank { "Penjualan" },
                waktu = it.penjualan.tanggal,
                beratGram = it.details.sumOf { detail -> detail.totalBerat },
                nilaiRupiah = it.penjualan.totalPenjualan,
                isSetoran = false
            )
        }
        return (dariSetoran + dariPenjualan)
            .sortedByDescending { it.waktu }
            .take(3)
    }
}
