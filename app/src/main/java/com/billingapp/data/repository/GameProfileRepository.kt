package com.billingapp.data.repository

import android.util.Log
import com.billingapp.data.api.GameProfileApiService
import com.billingapp.data.local.dao.GameProfileDao
import com.billingapp.data.local.entity.GameProfileEntity
import com.billingapp.data.model.CreateGameProfileRequest
import com.billingapp.data.model.GameProfile
import com.billingapp.data.model.UpdateGameProfileRequest
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameProfileRepository @Inject constructor(
    private val apiService: GameProfileApiService,
    private val dao: GameProfileDao
) {
    private val tag = "GameProfileRepository"

    fun getProfilesFlow(): Flow<List<GameProfileEntity>> {
        return dao.getAllProfiles()
    }

    suspend fun syncProfiles() {
        try {
            val response = apiService.getProfiles()
            val entities = response.profiles.map { it.toEntity() }
            dao.insertProfiles(entities)
            Log.d(tag, "Synced ${entities.size} profiles from backend")
        } catch (e: Exception) {
            Log.e(tag, "Failed to sync profiles", e)
            throw e
        }
    }

    suspend fun createProfile(name: String, settings: Map<String, String>): GameProfile {
        val request = CreateGameProfileRequest(name, settings)
        val profile = apiService.createProfile(request)
        dao.insertProfile(profile.toEntity())
        return profile
    }

    suspend fun updateProfile(profileId: String, request: UpdateGameProfileRequest): GameProfile {
        val profile = apiService.updateProfile(profileId, request)
        dao.updateProfile(profile.toEntity())
        return profile
    }

    suspend fun deleteProfile(profileId: String) {
        apiService.deleteProfile(profileId)
        dao.deleteProfile(profileId)
    }

    suspend fun syncUnsyncedProfiles() {
        try {
            val unsyncedProfiles = dao.getUnsyncedProfiles()
            unsyncedProfiles.forEach { profile ->
                val updateRequest = UpdateGameProfileRequest(
                    name = profile.name,
                    level = profile.level,
                    experience = profile.experience,
                    achievements = profile.achievements,
                    settings = profile.settings
                )
                apiService.updateProfile(profile.id, updateRequest)
                dao.markAsSynced(profile.id, System.currentTimeMillis())
            }
            Log.d(tag, "Synced ${unsyncedProfiles.size} unsynced profiles")
        } catch (e: Exception) {
            Log.e(tag, "Failed to sync unsynced profiles", e)
        }
    }

    private fun GameProfile.toEntity() = GameProfileEntity(
        id = id,
        userId = userId,
        name = name,
        level = level,
        experience = experience,
        achievements = achievements,
        settings = settings,
        createdAt = createdAt,
        updatedAt = updatedAt,
        isSynced = true,
        lastSyncedAt = System.currentTimeMillis()
    )
}
