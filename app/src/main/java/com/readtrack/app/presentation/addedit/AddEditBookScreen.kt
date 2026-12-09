package com.readtrack.app.presentation.addedit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AddEditBookScreen(
    bookId: String? = null,
    viewModel: AddEditBookViewModel = viewModel(),
    onSaved: () -> Unit = {}
) {

    val state by viewModel.uiState.collectAsState()

    val searchResults by viewModel.searchResults.collectAsState()
    val selectedBook by viewModel.selectedBook.collectAsState()

    LaunchedEffect(bookId) {
        if (bookId != null) {
            viewModel.loadBook(bookId)
        }
    }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    AddEditBookContent(
        bookId = bookId,
        state = state,
        searchResults = searchResults,
        onTitleChange = viewModel::onTitleChange,
        onAuthorChange = viewModel::onAuthorChange,
        onProgressChange = viewModel::onProgressChange,
        onSearch = viewModel::searchBooks,
        onSave = viewModel::saveBook,
        onDeleteConfirm = viewModel::deleteBook,
        onBookSelected = viewModel::selectBook,
        selectedBook = selectedBook,
    )
}