package com.readtrack.app.presentation.settings

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SettingsScreen(
    onLogout: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {

    val state by viewModel.uiState.collectAsState()

    SettingsContent(
        isLoading = state.isLoading,
        onLogoutClick = {
            viewModel.logout()
            onLogout()
        },
        onClearCacheClick = viewModel::clearCache
    )
}