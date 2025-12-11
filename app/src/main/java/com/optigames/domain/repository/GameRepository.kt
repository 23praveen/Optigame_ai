package com.optigames.domain.repository

import com.optigames.domain.Result
import com.optigames.domain.model.Game

interface GameRepository {
    suspend fun getFeaturedGames(): Result<List<Game>>
    suspend fun getGameById(id: String): Result<Game>
}
