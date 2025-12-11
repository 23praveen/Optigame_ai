package com.optigames.ui.base

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

abstract class OptiGameViewModel : ViewModel() {
    protected val vmScope: CoroutineScope
        get() = viewModelScope

    protected fun launchAsync(block: suspend () -> Unit): Job {
        return viewModelScope.launch {
            block()
        }
    }

    protected fun <T> launchWithLoading(
        onLoading: () -> Unit = {},
        block: suspend () -> Result<T>,
        onSuccess: (T) -> Unit,
        onError: (String) -> Unit
    ): Job {
        return viewModelScope.launch {
            onLoading()
            when (val result = block()) {
                is Result.Success -> onSuccess(result.data)
                is Result.Error -> onError(result.exception.message ?: "Unknown error")
                is Result.Loading -> {}
            }
        }
    }
}

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
    data object Loading : Result<Nothing>()
}
