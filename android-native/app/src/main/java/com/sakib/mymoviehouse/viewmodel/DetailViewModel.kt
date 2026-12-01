package com.sakib.mymoviehouse.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakib.mymoviehouse.data.model.Meta
import com.sakib.mymoviehouse.data.model.Stream
import com.sakib.mymoviehouse.data.repository.HomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val meta: Meta?, val streams: List<Stream>) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class DetailViewModel(private val repository: HomeRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    fun load(type: String, id: String) {
        viewModelScope.launch {
            _uiState.value = DetailUiState.Loading
            _uiState.value = try {
                val meta = repository.getMeta(type, id)
                val streams = repository.getStreams(type, id)
                DetailUiState.Success(meta, streams)
            } catch (e: Exception) {
                DetailUiState.Error(e.message ?: "Failed to load")
            }
        }
    }
}
