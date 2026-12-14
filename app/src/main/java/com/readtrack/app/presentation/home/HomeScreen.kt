package com.readtrack.app.presentation.home

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    onAddClick: () -> Unit = {},
    onBookClick: (String) -> Unit = {}
) {

    val state by viewModel.uiState.collectAsState()

    HomeContent(
        books = state.books,
        isLoading = state.isLoading,
        error = state.error,
        isOffline = state.isOffline,
        onAddClick = onAddClick,
        onBookClick = onBookClick
    )
}