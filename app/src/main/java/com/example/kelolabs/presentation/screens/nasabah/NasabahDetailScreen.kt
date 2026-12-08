package com.example.kelolabs.presentation.screens.nasabah

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.AppTopBar
import com.example.kelolabs.presentation.components.ConfirmDialog
import com.example.kelolabs.presentation.components.InfoRow
import com.example.kelolabs.presentation.navigation.navigateToNasabahEdit
import com.example.kelolabs.presentation.viewmodel.NasabahViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NasabahDetailScreen(
    navController: NavHostController,
    nasabahId: Long?,
    viewModel: NasabahViewModel = viewModel()
) {
    val nasabah by viewModel.selectedNasabah.collectAsState()
    var showConfirmNonaktif by remember { mutableStateOf(false) }

    LaunchedEffect(nasabahId) {
        nasabahId?.let { viewModel.pilihNasabah(it) }
    }

    if (showConfirmNonaktif) {
        ConfirmDialog(
            title = "Nonaktifkan Nasabah",
            message = "Nasabah ${nasabah?.nama} akan dinonaktifkan. Riwayat transaksi tetap tersimpan.",
            onConfirm = {
                nasabahId?.let { viewModel.nonaktifkanNasabah(it) }
                showConfirmNonaktif = false
                navController.popBackStack()
            },
            onDismiss = { showConfirmNonaktif = false }
        )
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = nasabah?.nama ?: "Detail Nasabah",
                onBack = { navController.popBackStack() }
            )
        },
        floatingActionButton = {
            if (nasabahId != null) {
                androidx.compose.material3.FloatingActionButton(
                    onClick = { navController.navigateToNasabahEdit(nasabahId) }
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                }
            }
        }
    ) { paddingValues ->
        nasabah?.let { n ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Informasi Nasabah",
                                style = MaterialTheme.typography.titleMedium
                            )
                            InfoRow("Nama", n.nama)
                            InfoRow("NIK", n.nik?.toString() ?: "-")
                            InfoRow("RT / RW", "${n.rt} / ${n.rw}")
                            InfoRow("Alamat", n.alamat ?: "-")
                            InfoRow("No. HP", n.noHp ?: "-")
                            InfoRow("DTKS", if (n.dtks) "Ya" else "Tidak")
                            InfoRow("Status", if (n.isActive) "Aktif" else "Nonaktif")
                        }
                    }
                }

                item {
                    if (n.isActive) {
                        Button(
                            onClick = { showConfirmNonaktif = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Nonaktifkan Nasabah")
                        }
                    }
                }
            }
        }
    }
}