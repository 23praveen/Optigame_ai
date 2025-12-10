package com.game.optimization.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "game_profiles",
    foreignKeys = [ForeignKey(
        entity = Game::class,
        parentColumns = ["packageName"],
        childColumns = ["gamePackageName"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("gamePackageName")]
)
data class GameProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val gamePackageName: String,
    val profileName: String,
    val isActive: Boolean
)
