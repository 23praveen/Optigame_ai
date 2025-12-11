package com.optigames.domain.usecase

import com.optigames.domain.Result
import com.optigames.domain.model.Game
import com.optigames.domain.repository.GameRepository
import javax.inject.Inject

class GetFeaturedGamesUseCase @Inject constructor(
    private val gameRepository: GameRepository
) {
    suspend operator fun invoke(): Result<List<Game>> {
        return gameRepository.getFeaturedGames()
    }
}
