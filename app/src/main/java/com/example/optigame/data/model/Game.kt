package com.example.optigame.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class Game(
    @PrimaryKey
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val rating: Double,
    val downloadCount: Long,
    val isInstalled: Boolean = false
)