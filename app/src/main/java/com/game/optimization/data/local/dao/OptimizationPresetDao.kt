package com.game.optimization.data.local.dao

import androidx.room.*
import com.game.optimization.data.local.entity.OptimizationPreset
import kotlinx.coroutines.flow.Flow

@Dao
interface OptimizationPresetDao {
    @Query("SELECT * FROM optimization_presets")
    fun getAllPresets(): Flow<List<OptimizationPreset>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: OptimizationPreset)
}
