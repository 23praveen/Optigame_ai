package com.example.optigame.data.repository

import com.example.optigame.data.local.GameDao
import com.example.optigame.data.model.Game
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OptiGameRepositoryImpl @Inject constructor(
    private val gameDao: GameDao,
    // private val gameService: GameService // We'll add this later
) : OptiGameRepository {
    
    override fun getAllGames(): Flow<List<Game>> {
        return gameDao.getAllGames()
    }
    
    override suspend fun getGameById(gameId: String): Game? {
        return gameDao.getGameById(gameId)
    }
    
    override suspend fun refreshGames() {
        // Placeholder data for now - in a real app, this would fetch from remote API
        val placeholderGames = listOf(
            Game(
                id = "1",
                title = "Sample Game 1",
                description = "This is a sample game for testing DI setup",
                category = "Action",
                rating = 4.5,
                downloadCount = 1000000
            ),
            Game(
                id = "2", 
                title = "Sample Game 2",
                description = "Another sample game",
                category = "Puzzle",
                rating = 4.2,
                downloadCount = 500000
            ),
            Game(
                id = "3",
                title = "Sample Game 3", 
                description = "Third sample game",
                category = "Adventure",
                rating = 4.8,
                downloadCount = 2000000
            )
        )
        
        gameDao.deleteAllGames()
        gameDao.insertGames(placeholderGames)
    }
    
    override suspend fun installGame(gameId: String) {
        val game = gameDao.getGameById(gameId)
        game?.let {
            val updatedGame = it.copy(isInstalled = true)
            gameDao.insertGame(updatedGame)
        }
    }
    
    override suspend fun uninstallGame(gameId: String) {
        val game = gameDao.getGameById(gameId)
        game?.let {
            val updatedGame = it.copy(isInstalled = false)
            gameDao.insertGame(updatedGame)
        }
    }
}