package com.readtrack.app.presentation.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.readtrack.app.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsUiState(
    val isLoading: Boolean = false
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState

    fun logout() {
        FirebaseAuth.getInstance().signOut()
    }

    fun clearCache() {
        viewModelScope.launch {

            _uiState.value = SettingsUiState(isLoading = true)

            withContext(Dispatchers.IO) {
                db.clearAllTables()
            }

            _uiState.value = SettingsUiState(isLoading = false)
        }
    }
}