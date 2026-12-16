package com.readtrack.app.presentation.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.readtrack.app.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = BookRepository(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        observeBooks()
        observeNetwork()
        // Single call: manages Firestore listener lifecycle + Room clearing based on connectivity
        repository.startNetworkAwareSync()
    }

    private fun observeBooks() {
        viewModelScope.launch {
            repository.observeBooks().collect { books ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    books = books
                )
            }
        }
    }

    private fun observeNetwork() {
        viewModelScope.launch {
            repository.networkMonitor.isOnline.collect { online ->
                _uiState.value = _uiState.value.copy(isOffline = !online)
            }
        }
    }
}