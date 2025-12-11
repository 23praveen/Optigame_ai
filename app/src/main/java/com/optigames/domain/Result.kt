package com.optigames.domain

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>()
    data object Loading : Result<Nothing>()

    fun getOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }

    fun exceptionOrNull(): Exception? = when (this) {
        is Error -> exception
        else -> null
    }
}

suspend fun <T, R> Result<T>.mapAsync(transform: suspend (T) -> R): Result<R> {
    return when (this) {
        is Result.Success -> {
            try {
                Result.Success(transform(this.data))
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
        is Result.Error -> Result.Error(this.exception)
        is Result.Loading -> Result.Loading
    }
}
