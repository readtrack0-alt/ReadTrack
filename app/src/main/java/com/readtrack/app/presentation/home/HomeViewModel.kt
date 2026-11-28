package com.readtrack.app.presentation.home

import androidx.lifecycle.ViewModel
import com.readtrack.app.data.repository.BookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel : ViewModel() {

    private val repository = BookRepository()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        observeBooks()
    }

    private fun observeBooks() {
        repository.listenToBooks(
            onResult = { books ->
                _uiState.value = HomeUiState(
                    isLoading = false,
                    books = books
                )
            },
            onError = { error ->
                _uiState.value = HomeUiState(
                    isLoading = false,
                    error = error
                )
            }
        )
    }
}