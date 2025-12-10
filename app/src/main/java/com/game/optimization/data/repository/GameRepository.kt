package com.game.optimization.data.repository

import com.game.optimization.data.local.dao.GameDao
import com.game.optimization.data.local.dao.GameProfileDao
import com.game.optimization.data.local.dao.OptimizationPresetDao
import com.game.optimization.data.local.entity.Game
import com.game.optimization.data.local.entity.GameProfile
import com.game.optimization.data.local.entity.OptimizationPreset
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GameRepository @Inject constructor(
    private val gameDao: GameDao,
    private val gameProfileDao: GameProfileDao,
    private val presetDao: OptimizationPresetDao
) {
    val allGames: Flow<List<Game>> = gameDao.getAllGames()
    
    suspend fun getGame(packageName: String): Game? = gameDao.getGame(packageName)

    suspend fun addGame(game: Game) {
        gameDao.insertGame(game)
    }
    
    suspend fun addGames(games: List<Game>) {
        gameDao.insertGames(games)
    }

    suspend fun removeGame(game: Game) {
        gameDao.deleteGame(game)
    }

    fun getProfilesForGame(packageName: String): Flow<List<GameProfile>> {
        return gameProfileDao.getProfilesForGame(packageName)
    }

    suspend fun addProfile(profile: GameProfile) {
        gameProfileDao.insertProfile(profile)
    }

    suspend fun removeProfile(profile: GameProfile) {
        gameProfileDao.deleteProfile(profile)
    }

    val allPresets: Flow<List<OptimizationPreset>> = presetDao.getAllPresets()

    suspend fun addPreset(preset: OptimizationPreset) {
        presetDao.insertPreset(preset)
    }
}
