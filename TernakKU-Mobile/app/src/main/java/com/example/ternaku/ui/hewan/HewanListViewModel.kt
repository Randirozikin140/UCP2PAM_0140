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

data class HewanListUiState(
    val items: List<HewanDto> = emptyList(),
    val status: UiState = UiState.Idle,
)

class HewanListViewModel(private val repository: HewanRepository) : ViewModel() {

    private val _status = MutableStateFlow<UiState>(UiState.Idle)

    /** Gabungan cache repository dan status. List otomatis berubah setelah create, update, atau delete. */
    val uiState: StateFlow<HewanListUiState> = combine(repository.hewanList, _status) { items, status ->
        HewanListUiState(items = items, status = status)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HewanListUiState())

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _status.value = UiState.Loading
            when (val result = repository.fetchAll()) {
                is Resource.Success -> {
                    _status.value = UiState.Success
                }
                is Resource.Error -> {
                    _status.value = UiState.Error(result.message)
                    if (result.isSessionExpired) _events.send(UiEvent.SessionExpired)
                }
            }
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            when (val result = repository.delete(id)) {
                is Resource.Success -> {
                    _events.send(UiEvent.ShowMessage("Data hewan berhasil dihapus"))
                }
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
        fun factory(repository: HewanRepository): ViewModelProvider.Factory =
            viewModelFactory { initializer { HewanListViewModel(repository) } }
    }
}
