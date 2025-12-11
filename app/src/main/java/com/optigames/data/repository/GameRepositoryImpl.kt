package com.optigames.data.repository

import com.optigames.domain.Result
import com.optigames.domain.model.Game
import com.optigames.domain.repository.GameRepository
import kotlinx.coroutines.delay
import javax.inject.Inject

class GameRepositoryImpl @Inject constructor() : GameRepository {
    override suspend fun getFeaturedGames(): Result<List<Game>> {
        return try {
            delay(500) // Simulate network delay
            Result.Success(getPlaceholderGames())
        } catch (e: Exception) {
            Result.Error(e as? Exception ?: Exception("Unknown error"))
        }
    }

    override suspend fun getGameById(id: String): Result<Game> {
        return try {
            delay(300)
            val game = getPlaceholderGames().find { it.id == id }
            if (game != null) {
                Result.Success(game)
            } else {
                Result.Error(Exception("Game not found"))
            }
        } catch (e: Exception) {
            Result.Error(e as? Exception ?: Exception("Unknown error"))
        }
    }

    private fun getPlaceholderGames(): List<Game> {
        return listOf(
            Game(
                id = "1",
                title = "Cyberpunk Chronicles",
                description = "An immersive sci-fi action RPG set in a dystopian future.",
                imageUrl = "https://via.placeholder.com/300x400?text=Cyberpunk",
                rating = 4.5f,
                genre = "Action RPG"
            ),
            Game(
                id = "2",
                title = "Deep Ocean Quest",
                description = "Explore the mysteries of the deep ocean with stunning visuals.",
                imageUrl = "https://via.placeholder.com/300x400?text=Ocean",
                rating = 4.2f,
                genre = "Adventure"
            ),
            Game(
                id = "3",
                title = "Stellar Conquest",
                description = "Conquer space and build your intergalactic empire.",
                imageUrl = "https://via.placeholder.com/300x400?text=Space",
                rating = 4.8f,
                genre = "Strategy"
            ),
            Game(
                id = "4",
                title = "Shadow Legends",
                description = "Master dark magic and defeat ancient evil forces.",
                imageUrl = "https://via.placeholder.com/300x400?text=Fantasy",
                rating = 4.3f,
                genre = "Fantasy"
            ),
            Game(
                id = "5",
                title = "Racing Horizon",
                description = "Experience high-speed racing with realistic physics.",
                imageUrl = "https://via.placeholder.com/300x400?text=Racing",
                rating = 4.6f,
                genre = "Racing"
            )
        )
    }
}
