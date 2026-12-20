package com.example.kelolabs.presentation.screens.setoran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kelolabs.data.entity.DetailSetoranDenganInfo
import com.example.kelolabs.utils.DateFormatter
import com.example.kelolabs.utils.WeightFormatter
import androidx.compose.material.icons.filled.Delete
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton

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
    val rincian: List<Pair<String, Long>>,
    val status: StatusSetoran
)

internal data class GrupTanggal(
    val hari: Long,
    val sisa: Boolean,
    val kartu: List<KartuSetoran>
)

// Satu kartu = satu nasabah dalam satu transaksi setoran (bisa berisi beberapa kategori).
internal fun kelompokkanSetoran(rows: List<DetailSetoranDenganInfo>): List<KartuSetoran> {
    return rows
        .groupBy { it.detail.sesiId to it.detail.nasabahId }
        .map { (kunci, isi) ->
            val pertama = isi.first()
            val terjual = isi.count { it.detail.status == "SOLD" }
            KartuSetoran(
                key = "${kunci.first}-${kunci.second}",
                sesiId = kunci.first,
                nasabahId = kunci.second,
                namaNasabah = pertama.nasabah.nama,
                rt = pertama.nasabah.rt,
                rw = pertama.nasabah.rw,
                waktu = isi.maxOf { it.detail.createdAt },
                totalGram = isi.sumOf { it.detail.beratGram },
                rincian = isi.sortedBy { it.detail.id }
                    .map { it.kategori.namaKategori to it.detail.beratGram },
                status = when {
                    terjual == 0 -> StatusSetoran.BELUM
                    terjual == isi.size -> StatusSetoran.TERJUAL
                    else -> StatusSetoran.SEBAGIAN
                }
            )
        }
        .sortedByDescending { it.waktu }
}

// Kelompokkan per tanggal. sisaDiAtas = tanggal lama (belum terjual) dipin di atas.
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
internal fun GrupHeader(grup: GrupTanggal, tampilkanSisa: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = when {
                !tampilkanSisa -> DateFormatter.formatTanggal(grup.hari)
                grup.sisa -> "Belum terjual"
                else -> "Hari ini"
            },
            style = MaterialTheme.typography.labelLarge,
            color = if (grup.sisa && tampilkanSisa) {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        if (tampilkanSisa) {
            Text(
                text = DateFormatter.formatTanggal(grup.hari),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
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
                        text = WeightFormatter.formatRingkas(kartu.totalGram),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (tampilkanStatus) {
                        StatusBadge(kartu.status)
                    }
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )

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
                            text = WeightFormatter.formatRingkas(beratGram),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            if (onEdit != null || onHapus != null) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                )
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
