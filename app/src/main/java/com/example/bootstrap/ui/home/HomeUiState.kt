package com.example.bootstrap.ui.home

data class HomeUiState(
    val message: String = "Loading message…",
    val modelInsight: String = "",
    val isLoading: Boolean = true,
    val isWorkScheduled: Boolean = false,
    val lastUpdatedLabel: String = ""
)
