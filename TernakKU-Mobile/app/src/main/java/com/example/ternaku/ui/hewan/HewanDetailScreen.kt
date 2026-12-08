package com.example.ternaku.ui.hewan

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternaku.data.remote.dto.HewanDto
import com.example.ternaku.ui.common.ConfirmDeleteDialog
import com.example.ternaku.ui.common.UiEvent
import com.example.ternaku.ui.common.UiState
import com.example.ternaku.ui.common.formatRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    viewModel: HewanDetailViewModel,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onSessionExpired: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val hewan = state.hewan
    val loadStatus = state.loadStatus
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
                UiEvent.NavigateBack -> onBack()
                UiEvent.SessionExpired -> onSessionExpired()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit, enabled = hewan != null) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                    IconButton(
                        onClick = { showDeleteDialog = true },
                        enabled = hewan != null && !state.isDeleting,
                    ) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            when {
                hewan != null -> HewanDetailCard(hewan)
                loadStatus is UiState.Error -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(loadStatus.message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = viewModel::load) { Text("Coba lagi") }
                }
                else -> CircularProgressIndicator()
            }
        }
    }

    if (showDeleteDialog && hewan != null) {
        ConfirmDeleteDialog(
            itemName = hewan.nama,
            onConfirm = {
                showDeleteDialog = false
                viewModel.delete()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun HewanDetailCard(hewan: HewanDto) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(hewan.nama, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            DetailRow(label = "ID", value = hewan.id.toString())
            DetailRow(label = "Jenis", value = hewan.jenis)
            DetailRow(label = "Tanggal lahir", value = hewan.tanggalLahir ?: "-")
            DetailRow(label = "Harga", value = formatRupiah(hewan.harga))
            DetailRow(label = "Status", value = hewan.status)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
