package com.game.optimization.data.local.dao

import androidx.room.*
import com.game.optimization.data.local.entity.Game
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM games ORDER BY displayName ASC")
    fun getAllGames(): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE packageName = :packageName")
    suspend fun getGame(packageName: String): Game?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: Game)
    
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertGames(games: List<Game>)

    @Delete
    suspend fun deleteGame(game: Game)
}
