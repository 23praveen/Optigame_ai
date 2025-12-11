package com.billingapp.data.local.dao

import androidx.room.*
import com.billingapp.data.local.entity.GameProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GameProfileDao {
    
    @Query("SELECT * FROM game_profiles")
    fun getAllProfiles(): Flow<List<GameProfileEntity>>
    
    @Query("SELECT * FROM game_profiles WHERE id = :profileId")
    suspend fun getProfile(profileId: String): GameProfileEntity?
    
    @Query("SELECT * FROM game_profiles WHERE isSynced = 0")
    suspend fun getUnsyncedProfiles(): List<GameProfileEntity>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: GameProfileEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfiles(profiles: List<GameProfileEntity>)
    
    @Update
    suspend fun updateProfile(profile: GameProfileEntity)
    
    @Query("DELETE FROM game_profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: String)
    
    @Query("UPDATE game_profiles SET isSynced = 1, lastSyncedAt = :syncTime WHERE id = :profileId")
    suspend fun markAsSynced(profileId: String, syncTime: Long)
}
