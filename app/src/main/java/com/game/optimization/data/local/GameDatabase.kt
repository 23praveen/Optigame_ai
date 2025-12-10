package com.game.optimization.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.game.optimization.data.local.dao.GameDao
import com.game.optimization.data.local.dao.GameProfileDao
import com.game.optimization.data.local.dao.OptimizationPresetDao
import com.game.optimization.data.local.entity.Game
import com.game.optimization.data.local.entity.GameProfile
import com.game.optimization.data.local.entity.OptimizationPreset

@Database(
    entities = [Game::class, GameProfile::class, OptimizationPreset::class],
    version = 1,
    exportSchema = false
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
    abstract fun gameProfileDao(): GameProfileDao
    abstract fun optimizationPresetDao(): OptimizationPresetDao
}
