package com.optigames.ui.base

sealed class UiState<out T> {
    data object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()

    fun getDataOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }

    fun isLoading(): Boolean = this is Loading

    fun getErrorOrNull(): String? = when (this) {
        is Error -> message
        else -> null
    }
}
