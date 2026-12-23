package com.example.kelolabs.presentation.screens.setoran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.presentation.components.KartuDaftar
import com.example.kelolabs.presentation.components.PemisahDaftar
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.WeightFormatter

internal enum class StatusSetoran(val label: String) {
    BELUM("Belum dijual"),
    SEBAGIAN("Sebagian terjual"),
    TERJUAL("Terjual")
}

internal data class KartuSetoran(
    val key: String,
    val sesiId: Long,
    val nasabahId: Long,
    val namaNasabah: String,
    val rt: Int,
    val rw: Int,
    val waktu: Long,
    val totalGram: Long,
    val sisaGram: Long,
    val rincian: List<Pair<String, Long>>,
    val status: StatusSetoran
)

internal data class GrupTanggal(
    val hari: Long,
    val sisa: Boolean,
    val kartu: List<KartuSetoran>
)

internal fun kelompokkanSetoran(rows: List<DetailSetoranDenganInfo>): List<KartuSetoran> {
    return rows
        .groupBy { it.detail.sesiId to it.detail.nasabahId }
        .map { (kunci, isi) ->
            val pertama = isi.first()
            val totalAwal = isi.sumOf { it.detail.beratGram }
            val sisa = isi.sumOf { it.detail.sisaBeratGram }
            KartuSetoran(
                key = "${kunci.first}-${kunci.second}",
                sesiId = kunci.first,
                nasabahId = kunci.second,
                namaNasabah = pertama.nasabah.nama,
                rt = pertama.nasabah.rt,
                rw = pertama.nasabah.rw,
                waktu = isi.maxOf { it.detail.createdAt },
                totalGram = totalAwal,
                sisaGram = sisa,
                rincian = isi.sortedBy { it.detail.id }
                    .map { it.kategori.namaKategori to it.detail.sisaBeratGram },
                status = when {
                    sisa <= 0 -> StatusSetoran.TERJUAL
                    sisa < totalAwal -> StatusSetoran.SEBAGIAN
                    else -> StatusSetoran.BELUM
                }
            )
        }
        .sortedByDescending { it.waktu }
}

internal fun kelompokkanPerTanggal(
    rows: List<DetailSetoranDenganInfo>,
    sisaDiAtas: Boolean
): List<GrupTanggal> {
    val hariIni = DateFormatter.awalHari(System.currentTimeMillis())
    val grup = rows
        .groupBy { DateFormatter.awalHari(it.detail.createdAt) }
        .map { (hari, isi) -> GrupTanggal(hari, hari < hariIni, kelompokkanSetoran(isi)) }

    return if (sisaDiAtas) {
        grup.sortedWith(compareBy({ it.hari >= hariIni }, { it.hari }))
    } else {
        grup.sortedByDescending { it.hari }
    }
}

@Composable
internal fun GrupHeader(
    grup: GrupTanggal,
    tampilkanSisa: Boolean,
    terbuka: Boolean = true,
    onToggle: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onToggle != null) {
                    Modifier
                        .clickable(onClick = onToggle)
                        .padding(vertical = 4.dp)
                } else Modifier
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = when {
                !tampilkanSisa -> DateFormatter.formatTanggal(grup.hari)
                grup.sisa -> "Belum terjual"
                else -> "Hari ini"
            },
            style = MaterialTheme.typography.titleMedium,
            color = if (grup.sisa && tampilkanSisa) {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.weight(1f)
        )
        if (tampilkanSisa) {
            Text(
                text = DateFormatter.formatTanggal(grup.hari),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (onToggle != null) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = if (terbuka) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (terbuka) "Sembunyikan setoran" else "Tampilkan setoran",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
internal fun SetoranCard(
    kartu: KartuSetoran,
    tampilkanStatus: Boolean = false,
    onEdit: (() -> Unit)? = null,
    onHapus: (() -> Unit)? = null
) {
    KartuDaftar {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = kartu.namaNasabah,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${DateFormatter.formatTanggal(kartu.waktu)} • RT ${"%03d".format(kartu.rt)} / RW ${"%03d".format(kartu.rw)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = WeightFormatter.format(kartu.sisaGram),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (kartu.sisaGram != kartu.totalGram) {
                        Text(
                            text = "dari ${WeightFormatter.format(kartu.totalGram)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (tampilkanStatus) {
                        StatusBadge(kartu.status)
                    }
                }
            }

            PemisahDaftar()

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                kartu.rincian.forEach { (namaKategori, beratGram) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = namaKategori,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = WeightFormatter.format(beratGram),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            if (onEdit != null || onHapus != null) {
                PemisahDaftar()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onEdit != null) {
                        OutlinedButton(
                            onClick = onEdit,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit")
                        }
                    }
                    if (onHapus != null) {
                        OutlinedButton(
                            onClick = onHapus,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Hapus")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusBadge(status: StatusSetoran) {
    val warna = when (status) {
        StatusSetoran.BELUM ->
            MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        StatusSetoran.TERJUAL ->
            MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        StatusSetoran.SEBAGIAN ->
            MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }
    Surface(
        color = warna.first,
        contentColor = warna.second,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
