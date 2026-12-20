package com.example.kelolabs.presentation.screens.nasabah

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.kelolabs.data.entity.NasabahEntity
import com.example.kelolabs.presentation.components.ContextualHeader
import com.example.kelolabs.presentation.components.EmptyState
import com.example.kelolabs.presentation.components.LoadingIndicator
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
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.NASABAH_FORM) }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Nasabah")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
        ) {
            ContextualHeader(
                title = "Daftar Nasabah",
                subtitle = "${nasabahList.count { it.isActive }} nasabah aktif",
                showLogo = true
            )

            if (isLoading) {
                LoadingIndicator(modifier = Modifier.weight(1f))
            } else {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { query ->
                        searchQuery = query
                        viewModel.cariNasabah(query)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    placeholder = { Text("Cari nama atau ID nasabah...") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )

                if (nasabahList.isEmpty()) {
                    EmptyState(
                        message = if (searchQuery.isNotBlank()) {
                            "Nasabah tidak ditemukan"
                        } else {
                            "Belum ada nasabah"
                        },
                        icon = Icons.Default.Person,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    val aktif = nasabahList.filter { it.isActive }
                    val nonaktif = nasabahList.filterNot { it.isActive }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 88.dp
                        )
                    ) {
                        itemsIndexed(aktif) { index, nasabah ->
                            NasabahRow(
                                nasabah = nasabah,
                                isFirst = index == 0,
                                isLast = index == aktif.lastIndex,
                                muted = false,
                                onClick = {
                                    navController.navigateToNasabahDetail(nasabah.id)
                                }
                            )
                        }

                        if (nonaktif.isNotEmpty()) {
                            item {
                                Text(
                                    text = "Nonaktif",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 4.dp, top = 20.dp, bottom = 8.dp)
                                )
                            }
                            itemsIndexed(nonaktif) { index, nasabah ->
                                NasabahRow(
                                    nasabah = nasabah,
                                    isFirst = index == 0,
                                    isLast = index == nonaktif.lastIndex,
                                    muted = true,
                                    onClick = {
                                        navController.navigateToNasabahDetail(nasabah.id)
                                    }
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
private fun NasabahRow(
    nasabah: NasabahEntity,
    isFirst: Boolean,
    isLast: Boolean,
    muted: Boolean = false,
    onClick: () -> Unit
) {
    val textColor = if (muted) {
        MaterialTheme.colorScheme.onSurfaceVariant
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val shape = RoundedCornerShape(
        topStart = if (isFirst) 16.dp else 0.dp,
        topEnd = if (isFirst) 16.dp else 0.dp,
        bottomStart = if (isLast) 16.dp else 0.dp,
        bottomEnd = if (isLast) 16.dp else 0.dp
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (muted) MaterialTheme.colorScheme.surfaceContainerLow
                else MaterialTheme.colorScheme.surfaceContainerLowest
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nasabah.nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (muted) {
                        "Nonaktif • RT ${"%03d".format(nasabah.rt)} / RW ${"%03d".format(nasabah.rw)}"
                    } else {
                        "RT ${"%03d".format(nasabah.rt)} / RW ${"%03d".format(nasabah.rw)} • " +
                            if (nasabah.dtks) "DTKS" else "Non-DTKS"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
        if (!isLast) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
            )
        }
    }
}
