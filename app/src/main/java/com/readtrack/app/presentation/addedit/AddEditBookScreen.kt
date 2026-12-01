package com.readtrack.app.presentation.addedit

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun AddEditBookScreen(
    bookId: String? = null,
    viewModel: AddEditBookViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onSaved: () -> Unit = {}
) {

    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) onSaved()
    }

    AddEditBookContent(
        bookId = bookId,
        state = state,
        onTitleChange = viewModel::onTitleChange,
        onAuthorChange = viewModel::onAuthorChange,
        onProgressChange = viewModel::onProgressChange,
        onSave = viewModel::saveBook
    )
}