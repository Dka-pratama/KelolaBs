
package com.example.kelolabs.presentation.screens.nasabah

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.kelolabs.presentation.components.EmptyState
import com.example.kelolabs.presentation.components.LoadingIndicator
import com.example.kelolabs.presentation.components.NasabahCard
import com.example.kelolabs.presentation.navigation.Routes
import com.example.kelolabs.presentation.navigation.navigateToNasabahDetail
import com.example.kelolabs.presentation.viewmodel.NasabahViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NasabahListScreen(
    navController: NavHostController,
    viewModel: NasabahViewModel = viewModel()
) {
    val nasabahList by viewModel.nasabahList.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var searchQuery by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            AppTopBar(
                title = "Data Nasabah",
                onBack = {
                    navController.popBackStack()
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    navController.navigate(Routes.NASABAH_FORM)
                }
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Tambah Nasabah"
                )
            }
        }
    ) { paddingValues ->

        if (isLoading) {
            LoadingIndicator()
        } else {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {

                // Search Bar berada di luar LazyColumn
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { query ->
                        searchQuery = query
                        viewModel.cariNasabah(query)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    placeholder = {
                        Text("Cari nasabah...")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                // Daftar nasabah
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    if (nasabahList.isEmpty()) {
                        item {
                            EmptyState(
                                message = if (searchQuery.isNotBlank()) {
                                    "Nasabah tidak ditemukan"
                                } else {
                                    "Belum ada nasabah"
                                },
                                icon = Icons.Default.Person
                            )
                        }
                    } else {
                        items(nasabahList) { nasabah ->
                            NasabahCard(
                                nasabah = nasabah,
                                onClick = {
                                    navController.navigateToNasabahDetail(
                                        nasabah.id
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
