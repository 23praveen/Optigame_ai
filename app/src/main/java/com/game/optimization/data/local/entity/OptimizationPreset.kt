package com.game.optimization.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "optimization_presets")
data class OptimizationPreset(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val jsonSettings: String
)
