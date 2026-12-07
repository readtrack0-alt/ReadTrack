package com.readtrack.app.presentation.addedit

data class AddEditUiState(
    val title: String = "",
    val author: String = "",
    val progress: String = "",
    val isSaving: Boolean = false,
    val error: String? = null,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false
)