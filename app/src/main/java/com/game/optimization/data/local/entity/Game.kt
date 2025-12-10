package com.game.optimization.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class Game(
    @PrimaryKey val packageName: String,
    val displayName: String,
    val detectedTimestamp: Long,
    val isManuallyAdded: Boolean
)
