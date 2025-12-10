package com.game.optimization.data.local.dao

import androidx.room.*
import com.game.optimization.data.local.entity.GameProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface GameProfileDao {
    @Query("SELECT * FROM game_profiles WHERE gamePackageName = :packageName")
    fun getProfilesForGame(packageName: String): Flow<List<GameProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: GameProfile)

    @Delete
    suspend fun deleteProfile(profile: GameProfile)
}
