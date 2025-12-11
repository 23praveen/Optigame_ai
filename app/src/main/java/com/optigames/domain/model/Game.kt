package com.optigames.domain.model

data class Game(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val rating: Float,
    val genre: String
)
