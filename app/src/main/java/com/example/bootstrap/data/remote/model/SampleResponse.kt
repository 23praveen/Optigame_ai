package com.example.bootstrap.data.remote.model

data class SampleResponse(
    val message: String = DEFAULT_MESSAGE
) {
    companion object {
        const val DEFAULT_MESSAGE = "Welcome to your Kotlin bootstrap!"
    }
}
