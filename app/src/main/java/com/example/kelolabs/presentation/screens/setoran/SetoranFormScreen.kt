package com.example.kelolabs.presentation.screens.setoran

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.viewmodel.KategoriViewModel
import com.example.kelolabs.presentation.viewmodel.NasabahViewModel
import com.example.kelolabs.presentation.viewmodel.SetoranViewModel
import com.example.kelolabs.utils.WeightFormatter
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.ChevronRight



private data class BarisSetoran(
    val kategoriId: Long,
    val namaKategori: String,
    val beratText: String,
    val detailId: Long? = null // terisi kalau baris ini sudah ada di DB
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetoranFormScreen(
    navController: NavHostController,
    sesiId: Long? = null,
    nasabahId: Long? = null,
    setoranViewModel: SetoranViewModel = viewModel(),
    nasabahViewModel: NasabahViewModel = viewModel(),
    kategoriViewModel: KategoriViewModel = viewModel()
) {
    val modeEdit = sesiId != null && nasabahId != null
    val nasabahList by nasabahViewModel.nasabahList.collectAsState()
    val setoranTercatat by setoranViewModel.setoranList.collectAsState()
    // Form setoran hanya untuk nasabah aktif.
    val nasabahAktif = nasabahList.filter { it.isActive }

// Nasabah yang sudah punya setoran di daftar Setoran
    val sudahDitambahkan = remember(setoranTercatat) {
        setoranTercatat.map { it.detail.nasabahId }.toSet()
    }

// Aktif DAN belum ditambahkan
    val nasabahTersedia = remember(nasabahAktif, sudahDitambahkan) {
        nasabahAktif.filter { it.id !in sudahDitambahkan }
    }
    val kategoriList by kategoriViewModel.kategoriList.collectAsState()
    val error by setoranViewModel.error.collectAsState()
    val isSaving by setoranViewModel.isSaving.collectAsState()
    val isSelesai by setoranViewModel.isSelesai.collectAsState()
    val kartuEdit by setoranViewModel.kartuEdit.collectAsState()

    var selectedNasabahId by remember { mutableStateOf<Long?>(null) }
    var pilihNasabah by remember { mutableStateOf(false) }
    var cariNasabah by remember { mutableStateOf("") }
    var kategoriMenuExpanded by remember { mutableStateOf(false) }
    var alreadyFilled by remember { mutableStateOf(false) }
    val baris = remember { mutableStateListOf<BarisSetoran>() }

    val nasabahFilter = remember(nasabahTersedia, cariNasabah) {
        val q = cariNasabah.trim()
        if (q.isBlank()) nasabahTersedia
        else nasabahTersedia.filter {
            it.nama.contains(q, ignoreCase = true) ||
                it.rt.toString().contains(q) ||
                it.rw.toString().contains(q)
        }
    }

    fun gramDari(row: BarisSetoran): Long =
        WeightFormatter.kgToGram(WeightFormatter.parseKg(row.beratText) ?: 0.0)

    LaunchedEffect(sesiId, nasabahId) {
        if (sesiId != null && nasabahId != null) {
            selectedNasabahId = nasabahId
            setoranViewModel.muatKartuEdit(sesiId, nasabahId)
        }
    }

    LaunchedEffect(kartuEdit) {
        if (modeEdit && !alreadyFilled && kartuEdit.isNotEmpty()) {
            kartuEdit.sortedBy { it.detail.id }.forEach { row ->
                baris.add(
                    BarisSetoran(
                        kategoriId = row.detail.kategoriId,
                        namaKategori = row.kategori.namaKategori,
                        beratText = WeightFormatter.formatAngka(row.detail.beratGram),
                        detailId = row.detail.id
                    )
                )
            }
            alreadyFilled = true
        }
    }

    LaunchedEffect(isSelesai) {
        if (isSelesai) {
            setoranViewModel.resetSelesai()
            navController.popBackStack()
        }
    }

    val totalGram = baris.sumOf { row ->
        WeightFormatter.parseKg(row.beratText)?.let { WeightFormatter.kgToGram(it) } ?: 0L
    }
    val bisaSimpan = selectedNasabahId != null &&
        baris.isNotEmpty() &&
        baris.all { (WeightFormatter.parseKg(it.beratText) ?: 0.0) > 0.0 }

    val namaNasabahTampil = if (modeEdit) {
        kartuEdit.firstOrNull()?.nasabah
            ?.let { "${it.nama} (RT ${"%03d".format(it.rt)} / RW ${"%03d".format(it.rw)})" } ?: "Memuat..."
    } else {
        nasabahAktif.find { it.id == selectedNasabahId }
            ?.let { "${it.nama} (RT ${"%03d".format(it.rt)} / RW ${"%03d".format(it.rw)})" } ?: ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ContextualHeader(
            title = if (modeEdit) "Edit Setoran" else "Tambah Setoran",
            subtitle = if (modeEdit) "Ubah kategori & berat" else "Catat setoran 1 nasabah",
            onBack = { navController.popBackStack() }
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            error?.let { pesan -> item { ErrorMessage(pesan) } }

            item {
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
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Nama Nasabah",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = namaNasabahTampil,
                                onValueChange = {},
                                readOnly = true,
                                enabled = true,
                                placeholder = { Text("Pilih nasabah") },
                                trailingIcon = { if (!modeEdit) Icon(Icons.Default.Search, contentDescription = null) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary
                                )
                            )
                            if (!modeEdit) {
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .clickable { pilihNasabah = true }
                                )
                            }
                        }
                        if (pilihNasabah) {
                            AlertDialog(
                                onDismissRequest = { pilihNasabah = false; cariNasabah = "" },
                                title = { Text("Pilih Nasabah") },
                                text = {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = cariNasabah,
                                            onValueChange = { cariNasabah = it },
                                            placeholder = { Text("Cari nama / RT / RW") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        if (nasabahTersedia.isEmpty()) {
                                            Text("Semua nasabah aktif sudah ditambahkan", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        } else if (nasabahFilter.isEmpty()) {
                                            Text("Tidak ada hasil", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        } else {

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(max = 400.dp)
                                                    .verticalScroll(rememberScrollState()),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                nasabahFilter.forEach { nasabah ->
                                                    Card(
                                                        onClick = {
                                                            selectedNasabahId = nasabah.id
                                                            pilihNasabah = false
                                                            cariNasabah = ""
                                                        },
                                                        modifier = Modifier.fillMaxWidth(),
                                                        shape = RoundedCornerShape(16.dp),
                                                        colors = CardDefaults.cardColors(
                                                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                                        ),
                                                        border = BorderStroke(
                                                            1.dp,
                                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                                        )
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 16.dp, vertical = 16.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                                        ) {
                                                            // Avatar nasabah
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(50.dp)
                                                                    .clip(CircleShape)
                                                                    .background(
                                                                        MaterialTheme.colorScheme.secondaryContainer
                                                                    ),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Outlined.Person,
                                                                    contentDescription = null,
                                                                    modifier = Modifier.size(27.dp),
                                                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                                                )
                                                            }

                                                            // Informasi nasabah
                                                            Column(
                                                                modifier = Modifier.weight(1f),
                                                                verticalArrangement = Arrangement.spacedBy(5.dp)
                                                            ) {
                                                                Text(
                                                                    text = nasabah.nama,
                                                                    style = MaterialTheme.typography.titleMedium,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    color = MaterialTheme.colorScheme.onSurface
                                                                )

                                                                Row(
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Outlined.LocationOn,
                                                                        contentDescription = null,
                                                                        modifier = Modifier.size(15.dp),
                                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                                    )

                                                                    Text(
                                                                        text = "RT ${"%03d".format(nasabah.rt)} · RW ${"%03d".format(nasabah.rw)}",
                                                                        style = MaterialTheme.typography.bodyMedium,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                                    )
                                                                }
                                                            }

                                                            // Indikator pilih
                                                            Icon(
                                                                imageVector = Icons.Outlined.ChevronRight,
                                                                contentDescription = "Pilih nasabah",
                                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                confirmButton = {},
                                dismissButton = { TextButton(onClick = { pilihNasabah = false; cariNasabah = "" }) { Text("Tutup") } }
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kategori & Berat",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Box {
                        Button(
                            onClick = { kategoriMenuExpanded = true },
                            enabled = kategoriList.isNotEmpty(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Tambah Kategori",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        DropdownMenu(
                            expanded = kategoriMenuExpanded,
                            onDismissRequest = { kategoriMenuExpanded = false }
                        ) {
                            val terpakai = baris.map { it.kategoriId }.toSet()
                            val tersedia = kategoriList.filter { it.id !in terpakai }
                            if (tersedia.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Semua kategori sudah dipakai") },
                                    onClick = {},
                                    enabled = false
                                )
                            } else {
                                tersedia.forEach { kategori ->
                                    DropdownMenuItem(
                                        text = { Text(kategori.namaKategori) },
                                        onClick = {
                                            baris.add(
                                                BarisSetoran(
                                                    kategoriId = kategori.id,
                                                    namaKategori = kategori.namaKategori,
                                                    beratText = ""
                                                )
                                            )
                                            kategoriMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    if (baris.isEmpty()) {
                        Text(
                            text = "Belum ada kategori. Tambahkan kategori lalu isi beratnya.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    } else {
                        Column {
                            baris.forEachIndexed { index, row ->
                                KategoriBaris(
                                    baris = row,
                                    onBeratChange = { baris[index] = row.copy(beratText = it) },
                                    onHapus = { baris.removeAt(index) }
                                )
                                if (index != baris.lastIndex) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Berat (${baris.size} kategori)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = WeightFormatter.formatRingkas(totalGram),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Button(
                    onClick = {
                        val nasabahId = selectedNasabahId ?: return@Button
                        val sesi = sesiId
                        if (sesi != null) {
                            val dipakai = baris.mapNotNull { it.detailId }.toSet()
                            setoranViewModel.simpanEditSetoran(
                                sesiId = sesi,
                                nasabahId = nasabahId,
                                perubahan = baris.mapNotNull { row ->
                                    row.detailId?.let { it to gramDari(row) }
                                },
                                tambahan = baris.filter { it.detailId == null }
                                    .map { it.kategoriId to gramDari(it) },
                                hapus = kartuEdit.map { it.detail.id }.filter { it !in dipakai }
                            )
                        } else {
                            setoranViewModel.simpanSetoran(
                                nasabahId = nasabahId,
                                items = baris.map { row -> row.kategoriId to gramDari(row) }
                            )
                        }
                    },
                    enabled = bisaSimpan && !isSaving,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (modeEdit) "Simpan Perubahan" else "Simpan Setoran")
                }
            }
        }
    }
}

@Composable
private fun KategoriBaris(
    baris: BarisSetoran,
    onBeratChange: (String) -> Unit,
    onHapus: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = baris.namaKategori,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        BasicTextField(
            value = baris.beratText,
            onValueChange = onBeratChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.End
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            decorationBox = { innerTextField ->
                Box(contentAlignment = Alignment.CenterEnd) {
                    if (baris.beratText.isEmpty()) {
                        Text(
                            text = "0",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier
                .width(72.dp)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = MaterialTheme.shapes.small
                )
                .background(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.small
                )
                .padding(horizontal = 8.dp, vertical = 8.dp)
        )
        Text(
            text = "kg",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        IconButton(
            onClick = onHapus,
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Hapus ${baris.namaKategori}",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
