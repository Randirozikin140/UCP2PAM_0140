package com.example.ternaku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternaku.data.remote.dto.HewanRequest
import com.example.ternaku.data.repository.HewanRepository
import com.example.ternaku.data.repository.Resource
import com.example.ternaku.ui.common.UiEvent
import com.example.ternaku.ui.common.UiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HewanFormUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,
    val isEditMode: Boolean = false,
    val loadStatus: UiState = UiState.Idle,
    val saveStatus: UiState = UiState.Idle,
)

/** ViewModel form tambah (hewanId = null) dan edit (hewanId berisi id hewan). */
class HewanFormViewModel(
    private val repository: HewanRepository,
    private val hewanId: Int?,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanFormUiState(isEditMode = hewanId != null))
    val uiState: StateFlow<HewanFormUiState> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        if (hewanId != null) loadExisting(hewanId)
    }

    private fun loadExisting(id: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(loadStatus = UiState.Loading) }
            when (val result = repository.fetchById(id)) {
                is Resource.Success -> {
                    val hewan = result.data
                    _uiState.update {
                        it.copy(
                            nama = hewan.nama,
                            jenis = hewan.jenis,
                            tanggalLahir = hewan.tanggalLahir.orEmpty(),
                            harga = hewan.harga.toString(),
                            status = hewan.status,
                            loadStatus = UiState.Success,
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(loadStatus = UiState.Error(result.message)) }
                    if (result.isSessionExpired) _events.send(UiEvent.SessionExpired)
                }
            }
        }
    }

    fun onNamaChange(value: String) = _uiState.update { it.copy(nama = value, namaError = null) }

    fun onJenisChange(value: String) = _uiState.update { it.copy(jenis = value, jenisError = null) }

    fun onTanggalLahirChange(value: String) =
        _uiState.update { it.copy(tanggalLahir = value, tanggalError = null) }

    fun onHargaChange(value: String) =
        _uiState.update { it.copy(harga = value.filter(Char::isDigit), hargaError = null) }

    fun onStatusChange(value: String) = _uiState.update { it.copy(status = value) }

    /** Validasi field wajib, lalu POST (tambah) atau PUT (edit). */
    fun save() {
        val state = _uiState.value
        val hargaValue = state.harga.toIntOrNull()

        val namaError = if (state.nama.isBlank()) "Nama hewan wajib diisi" else null
        val jenisError = if (state.jenis.isBlank()) "Jenis hewan wajib diisi" else null
        val tanggalError = when {
            state.tanggalLahir.isBlank() -> "Tanggal lahir wajib diisi"
            !DATE_REGEX.matches(state.tanggalLahir.trim()) -> "Format harus YYYY-MM-DD"
            else -> null
        }
        val hargaError = when {
            state.harga.isBlank() -> "Harga wajib diisi"
            hargaValue == null || hargaValue <= 0 -> "Harga harus berupa angka lebih dari 0"
            else -> null
        }

        if (listOf(namaError, jenisError, tanggalError, hargaError).any { it != null }) {
            _uiState.update {
                it.copy(
                    namaError = namaError,
                    jenisError = jenisError,
                    tanggalError = tanggalError,
                    hargaError = hargaError,
                )
            }
            return
        }

        val request = HewanRequest(
            nama = state.nama.trim(),
            jenis = state.jenis.trim(),
            tanggalLahir = state.tanggalLahir.trim(),
            harga = hargaValue ?: 0,
            status = state.status,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(saveStatus = UiState.Loading) }
            val result = if (hewanId == null) {
                repository.create(request)
            } else {
                repository.update(hewanId, request)
            }
            when (result) {
                is Resource.Success -> {
                    _uiState.update { it.copy(saveStatus = UiState.Success) }
                    _events.send(UiEvent.NavigateBack)
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(saveStatus = UiState.Error(result.message)) }
                    if (result.isSessionExpired) _events.send(UiEvent.SessionExpired)
                }
            }
        }
    }

    companion object {
        private val DATE_REGEX = Regex("""\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\d|3[01])""")

        fun factory(repository: HewanRepository, hewanId: Int?): ViewModelProvider.Factory =
            viewModelFactory { initializer { HewanFormViewModel(repository, hewanId) } }
    }
}
