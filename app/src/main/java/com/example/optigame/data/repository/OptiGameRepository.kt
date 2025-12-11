package com.example.optigame.data.repository

import com.example.optigame.data.model.Game
import kotlinx.coroutines.flow.Flow

interface OptiGameRepository {
    fun getAllGames(): Flow<List<Game>>
    suspend fun getGameById(gameId: String): Game?
    suspend fun refreshGames()
    suspend fun installGame(gameId: String)
    suspend fun uninstallGame(gameId: String)
}