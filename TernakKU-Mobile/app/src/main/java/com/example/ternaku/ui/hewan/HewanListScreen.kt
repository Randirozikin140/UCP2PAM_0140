package com.example.ternaku.ui.hewan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
fun HewanListScreen(
    viewModel: HewanListViewModel,
    isAdmin: Boolean,
    onAddClick: () -> Unit,
    onItemClick: (Int) -> Unit,
    onEditClick: (Int) -> Unit,
    onLogout: () -> Unit,
    onSessionExpired: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var pendingDelete by remember { mutableStateOf<HewanDto?>(null) }

    // Pesan snackbar dan kejadian sesi habis dikirim dari ViewModel
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.text)
                UiEvent.SessionExpired -> onSessionExpired()
                UiEvent.NavigateBack -> Unit
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Data Hewan", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    actionIconContentColor = Color.White,
                    titleContentColor = Color.White,
                ),
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
                    }
                    TextButton(onClick = onLogout) {
                        Text("Logout", color = Color.White)
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah hewan")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = state.status is UiState.Loading,
            onRefresh = viewModel::refresh,
            modifier = Modifier.padding(innerPadding),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.items.isEmpty()) {
                    item { EmptyState(status = state.status, onRetry = viewModel::refresh) }
                } else {
                    items(state.items, key = { it.id }) { hewan ->
                        HewanCard(
                            hewan = hewan,
                            isAdmin = isAdmin,
                            onClick = { onItemClick(hewan.id) },
                            onEdit = { onEditClick(hewan.id) },
                            onDelete = { pendingDelete = hewan },
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { hewan ->
        ConfirmDeleteDialog(
            itemName = hewan.nama,
            onConfirm = {
                viewModel.delete(hewan.id)
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun HewanCard(
    hewan: HewanDto,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(hewan.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "${hewan.jenis} • Lahir: ${hewan.tanggalLahir ?: "-"}",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text("Status: ${hewan.status}", style = MaterialTheme.typography.labelLarge)
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }
            if (isAdmin) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun EmptyState(status: UiState, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (status) {
            is UiState.Error -> {
                Text(status.message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Button(onClick = onRetry) { Text("Coba lagi") }
            }
            UiState.Success -> Text("Belum ada data hewan.")
            UiState.Idle, UiState.Loading -> CircularProgressIndicator()
        }
    }
}