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
        repository.listenToBooks()
    }

    private fun observeBooks() {
        viewModelScope.launch {
            repository.observeBooks().collect { books ->
                _uiState.value = HomeUiState(
                    isLoading = false,
                    books = books
                )
            }
        }
    }
}