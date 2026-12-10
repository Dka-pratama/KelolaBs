package com.example.kelolabs.presentation.screens.kategori

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.data.entity.KategoriSampahEntity
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.EmptyState
import com.example.kelolabs.presentation.components.ErrorMessage
import com.example.kelolabs.presentation.viewmodel.KategoriViewModel
import com.example.kelolabs.utils.CurrencyFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KategoriScreen(
    navController: NavHostController,
    viewModel: KategoriViewModel = viewModel()
) {
    val kategoriList by viewModel.kategoriList.collectAsState()
    val error by viewModel.error.collectAsState()

    var showForm by remember { mutableStateOf(false) }
    var editId by remember { mutableStateOf<Long?>(null) }
    var namaInput by remember { mutableStateOf("") }
    var hargaInput by remember { mutableStateOf("") }

    fun bukaTambah() {
        editId = null
        namaInput = ""
        hargaInput = ""
        showForm = true
    }

    fun bukaEdit(kategori: KategoriSampahEntity) {
        editId = kategori.id
        namaInput = kategori.namaKategori
        hargaInput = if (kategori.hargaPerKg > 0) kategori.hargaPerKg.toString() else ""
        showForm = true
    }

    if (showForm) {
        AlertDialog(
            onDismissRequest = { showForm = false },
            title = { Text(if (editId == null) "Tambah Kategori" else "Edit Kategori") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = namaInput,
                        onValueChange = { namaInput = it.replace("\n", " ") },
                        label = { Text("Nama Kategori") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = hargaInput,
                        onValueChange = { input -> hargaInput = input.filter { it.isDigit() } },
                        label = { Text("Harga (Rp/kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = namaInput.isNotBlank(),
                    onClick = {
                        val id = editId
                        val harga = hargaInput.toLongOrNull() ?: 0L
                        if (id == null) viewModel.tambahKategori(namaInput, harga)
                        else viewModel.ubahKategori(id, namaInput, harga)
                        showForm = false
                    }
                ) { Text("Simpan") }
            },
            dismissButton = {
                Row {
                    editId?.let { id ->
                        TextButton(onClick = {
                            viewModel.nonaktifkanKategori(id)
                            showForm = false
                        }) {
                            Text("Nonaktifkan", color = MaterialTheme.colorScheme.error)
                        }
                    }
                    TextButton(onClick = { showForm = false }) { Text("Batal") }
                }
            }
        )
    }

    Scaffold(
        topBar = {
            ContextualHeader(
                title = "Kategori Sampah",
                subtitle = "${kategoriList.size} kategori aktif",
                onBack = { navController.popBackStack() },
                actions = {
                    Button(
                        onClick = { bukaTambah() },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tambah", style = MaterialTheme.typography.labelSmall)
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            error?.let { item { ErrorMessage(it) } }

            if (kategoriList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillParentMaxHeight(0.6f)
                    ) {
                        EmptyState(
                            message = "Belum ada kategori. Tambah kategori sampah dulu.",
                            icon = Icons.Outlined.Category
                        )
                    }
                }
            } else {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column {
                            kategoriList.forEachIndexed { index, kategori ->
                                if (index > 0) {
                                    HorizontalDivider(
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    )
                                }
                                KategoriRow(
                                    kategori = kategori,
                                    onEdit = { bukaEdit(kategori) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KategoriRow(
    kategori: KategoriSampahEntity,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = kategori.namaKategori,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (kategori.hargaPerKg > 0)
                    "${CurrencyFormatter.format(kategori.hargaPerKg)}/kg"
                else "Harga belum diatur",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
        Surface(
            onClick = onEdit,
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Text("Edit", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}