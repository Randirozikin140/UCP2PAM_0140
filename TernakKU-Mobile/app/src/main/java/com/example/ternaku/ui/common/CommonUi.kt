package com.example.ternaku.ui.common

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import java.text.NumberFormat
import java.util.Locale

/** Status UI: idle, loading, success, atau error dengan pesan. */
sealed interface UiState {
    data object Idle : UiState
    data object Loading : UiState
    data object Success : UiState
    data class Error(val message: String) : UiState
}

/** Kejadian sekali pakai dari ViewModel ke UI: snackbar, navigasi, atau sesi habis. */
sealed interface UiEvent {
    data class ShowMessage(val text: String) : UiEvent
    data object NavigateBack : UiEvent
    data object SessionExpired : UiEvent
}

fun formatRupiah(value: Int): String =
    "Rp " + NumberFormat.getNumberInstance(Locale("id", "ID")).format(value.toLong())

@Composable
fun ConfirmDeleteDialog(
    itemName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Hapus data hewan?") },
        text = { Text("Data \"$itemName\" akan dihapus permanen.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Hapus", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
