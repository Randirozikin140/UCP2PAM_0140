package com.example.ternaku.ui.hewan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternaku.data.remote.dto.HewanDto
import com.example.ternaku.data.repository.HewanRepository
import com.example.ternaku.data.repository.Resource
import com.example.ternaku.ui.common.UiEvent
import com.example.ternaku.ui.common.UiState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HewanDetailUiState(
    val hewan: HewanDto? = null,
    val loadStatus: UiState = UiState.Idle,
    val isDeleting: Boolean = false,
)

class HewanDetailViewModel(
    private val repository: HewanRepository,
    private val hewanId: Int,
) : ViewModel() {

    private val _loadStatus = MutableStateFlow<UiState>(UiState.Idle)
    private val _isDeleting = MutableStateFlow(false)

    /** Dibaca dari cache repository, jadi otomatis berubah ketika hewan ini diedit. */
    val uiState: StateFlow<HewanDetailUiState> = combine(
        repository.observeById(hewanId),
        _loadStatus,
        _isDeleting,
    ) { hewan, loadStatus, isDeleting ->
        HewanDetailUiState(hewan = hewan, loadStatus = loadStatus, isDeleting = isDeleting)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HewanDetailUiState())

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _loadStatus.value = UiState.Loading
            when (val result = repository.fetchById(hewanId)) {
                is Resource.Success -> {
                    _loadStatus.value = UiState.Success
                }
                is Resource.Error -> {
                    _loadStatus.value = UiState.Error(result.message)
                    if (result.isSessionExpired) _events.send(UiEvent.SessionExpired)
                }
            }
        }
    }

    fun delete() {
        viewModelScope.launch {
            _isDeleting.value = true
            val result = repository.delete(hewanId)
            _isDeleting.value = false
            when (result) {
                is Resource.Success -> _events.send(UiEvent.NavigateBack)
                is Resource.Error -> {
                    if (result.isSessionExpired) {
                        _events.send(UiEvent.SessionExpired)
                    } else {
                        _events.send(UiEvent.ShowMessage(result.message))
                    }
                }
            }
        }
    }

    companion object {
        fun factory(repository: HewanRepository, hewanId: Int): ViewModelProvider.Factory =
            viewModelFactory { initializer { HewanDetailViewModel(repository, hewanId) } }
    }
}
