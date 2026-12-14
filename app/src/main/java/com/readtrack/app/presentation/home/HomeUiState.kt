package com.readtrack.app.presentation.home

import com.readtrack.app.data.model.Book

data class HomeUiState(
    val isLoading: Boolean = true,
    val books: List<Book> = emptyList(),
    val error: String? = null,
    val isOffline: Boolean = false
)