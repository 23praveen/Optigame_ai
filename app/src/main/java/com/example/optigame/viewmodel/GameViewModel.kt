package com.example.optigame.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.optigame.data.repository.OptiGameRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GameViewModel @Inject constructor(
    private val repository: OptiGameRepository
) : ViewModel() {
    
    fun loadGames() {
        viewModelScope.launch {
            repository.refreshGames()
        }
    }
    
    fun installGame(gameId: String) {
        viewModelScope.launch {
            repository.installGame(gameId)
        }
    }
    
    fun uninstallGame(gameId: String) {
        viewModelScope.launch {
            repository.uninstallGame(gameId)
        }
    }
}