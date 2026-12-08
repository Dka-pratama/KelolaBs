package com.example.kelolabs.presentation.screens.setoran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.presentation.components.AppTopBar
import com.example.kelolabs.presentation.navigation.navigateToSetoranForm
import com.example.kelolabs.presentation.viewmodel.SetoranViewModel
import com.example.kelolabs.utils.DateFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetoranScreen(
    navController: NavHostController,
    viewModel: SetoranViewModel = viewModel()
) {
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = { AppTopBar(title = "Setoran", onBack = { navController.popBackStack() }) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    viewModel.mulaiSesi()
                    // navigate setelah sesi dibuat — lihat SetoranFormScreen
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Mulai Sesi")
            }
        }
    ) { paddingValues ->
        // Setelah sesi dibuat, navigate ke form
        val aktiveSesiId by viewModel.aktiveSesiId.collectAsState()
        aktiveSesiId?.let { sesiId ->
            navController.navigateToSetoranForm(sesiId)
            viewModel.resetSesiId()
        }
    }
}