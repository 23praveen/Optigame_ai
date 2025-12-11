package com.optigames.ui.home

import androidx.lifecycle.viewModelScope
import com.optigames.domain.Result
import com.optigames.domain.model.Game
import com.optigames.domain.usecase.GetFeaturedGamesUseCase
import com.optigames.ui.base.OptiGameViewModel
import com.optigames.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getFeaturedGamesUseCase: GetFeaturedGamesUseCase
) : OptiGameViewModel() {

    private val _gamesState = MutableStateFlow<UiState<List<Game>>>(UiState.Loading)
    val gamesState: StateFlow<UiState<List<Game>>> = _gamesState.asStateFlow()

    init {
        loadFeaturedGames()
    }

    fun loadFeaturedGames() {
        viewModelScope.launch {
            _gamesState.value = UiState.Loading
            when (val result = getFeaturedGamesUseCase()) {
                is Result.Success -> {
                    _gamesState.value = UiState.Success(result.data)
                }
                is Result.Error -> {
                    _gamesState.value = UiState.Error(
                        result.exception.message ?: "Failed to load games"
                    )
                }
                is Result.Loading -> {
                    _gamesState.value = UiState.Loading
                }
            }
        }
    }
}
