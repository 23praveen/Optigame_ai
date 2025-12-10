package com.game.optimization.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.game.optimization.data.local.entity.Game
import com.game.optimization.data.local.entity.GameProfile
import com.game.optimization.data.repository.GameRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class GameViewModel @Inject constructor(
    private val repository: GameRepository
) : ViewModel() {

    val allGames = repository.allGames

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState

    // Fake subscription check
    private val isPremiumUser = true 

    fun addManualGame(packageName: String, displayName: String) {
        if (!isPremiumUser) {
            _uiState.value = UiState.Error("Subscription required to add manual games")
            return
        }
        
        if (packageName.isBlank() || displayName.isBlank()) {
             _uiState.value = UiState.Error("Invalid input")
             return
        }

        viewModelScope.launch {
            repository.addGame(Game(packageName, displayName, System.currentTimeMillis(), true))
            _uiState.value = UiState.Success("Game added")
        }
    }

    fun addProfile(gamePackageName: String, profileName: String) {
        if (profileName.isBlank()) {
             _uiState.value = UiState.Error("Profile name required")
             return
        }

        viewModelScope.launch {
            repository.addProfile(GameProfile(
                gamePackageName = gamePackageName,
                profileName = profileName,
                isActive = false
            ))
            _uiState.value = UiState.Success("Profile created")
        }
    }

    sealed class UiState {
        object Idle : UiState()
        data class Error(val message: String) : UiState()
        data class Success(val message: String) : UiState()
    }
}
