package com.example.ternaku.ui.hewan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternaku.ui.common.UiEvent
import com.example.ternaku.ui.common.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    viewModel: HewanFormViewModel,
    onBack: () -> Unit,
    onSessionExpired: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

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
                title = { Text(if (state.isEditMode) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val loadStatus = state.loadStatus
        val saveStatus = state.saveStatus

        if (loadStatus is UiState.Loading) {
            Box(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (loadStatus is UiState.Error) {
                    Text(loadStatus.message, color = MaterialTheme.colorScheme.error)
                }

                FormTextField(
                    value = state.nama,
                    onValueChange = viewModel::onNamaChange,
                    label = "Nama hewan",
                    error = state.namaError,
                )
                FormTextField(
                    value = state.jenis,
                    onValueChange = viewModel::onJenisChange,
                    label = "Jenis (contoh: Sapi, Kambing)",
                    error = state.jenisError,
                )
                FormTextField(
                    value = state.tanggalLahir,
                    onValueChange = viewModel::onTanggalLahirChange,
                    label = "Tanggal lahir (YYYY-MM-DD)",
                    error = state.tanggalError,
                )
                FormTextField(
                    value = state.harga,
                    onValueChange = viewModel::onHargaChange,
                    label = "Harga (Rp)",
                    error = state.hargaError,
                    keyboardType = KeyboardType.Number,
                )

                Text("Status", style = MaterialTheme.typography.titleSmall)
                listOf("tersedia", "terjual").forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.onStatusChange(option) },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = state.status == option, onClick = null)
                        Text(option.replaceFirstChar { it.uppercase() })
                    }
                }

                if (saveStatus is UiState.Error) {
                    Text(saveStatus.message, color = MaterialTheme.colorScheme.error)
                }

                Button(
                    onClick = viewModel::save,
                    enabled = saveStatus !is UiState.Loading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    if (saveStatus is UiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    } else {
                        Text(if (state.isEditMode) "Perbarui" else "Simpan")
                    }
                }
            }
        }
    }
}

@Composable
private fun FormTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth(),
    )
}
