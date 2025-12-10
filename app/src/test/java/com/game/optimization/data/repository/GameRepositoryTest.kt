package com.game.optimization.data.repository

import com.game.optimization.data.local.dao.GameDao
import com.game.optimization.data.local.dao.GameProfileDao
import com.game.optimization.data.local.dao.OptimizationPresetDao
import com.game.optimization.data.local.entity.Game
import com.game.optimization.data.local.entity.GameProfile
import com.game.optimization.data.local.entity.OptimizationPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.util.concurrent.CopyOnWriteArrayList

class GameRepositoryTest {

    private lateinit var gameDao: FakeGameDao
    private lateinit var profileDao: FakeGameProfileDao
    private lateinit var presetDao: FakePresetDao
    private lateinit var repository: GameRepository

    @Before
    fun setup() {
        gameDao = FakeGameDao()
        profileDao = FakeGameProfileDao()
        presetDao = FakePresetDao()
        repository = GameRepository(gameDao, profileDao, presetDao)
    }

    @Test
    fun addGame_persistsGame() = runBlocking {
        val game = Game("com.test", "Test Game", 0L, false)
        repository.addGame(game)
        
        val retrieved = repository.getGame("com.test")
        assertEquals(game, retrieved)
    }

    @Test
    fun addProfile_persistsProfile() = runBlocking {
        val profile = GameProfile(0, "com.test", "Performance", true)
        repository.addProfile(profile)
        
        // In a real test we'd collect the flow, here we just check the fake
        assertTrue(profileDao.profiles.contains(profile))
    }
}

class FakeGameDao : GameDao {
    private val games = CopyOnWriteArrayList<Game>()

    override fun getAllGames(): Flow<List<Game>> = flowOf(games)

    override suspend fun getGame(packageName: String): Game? = games.find { it.packageName == packageName }

    override suspend fun insertGame(game: Game) {
        games.removeIf { it.packageName == game.packageName }
        games.add(game)
    }

    override suspend fun insertGames(newGames: List<Game>) {
        // Simple implementation
        newGames.forEach { insertGame(it) }
    }

    override suspend fun deleteGame(game: Game) {
        games.remove(game)
    }
}

class FakeGameProfileDao : GameProfileDao {
    val profiles = CopyOnWriteArrayList<GameProfile>()

    override fun getProfilesForGame(packageName: String): Flow<List<GameProfile>> {
        return flowOf(profiles.filter { it.gamePackageName == packageName })
    }

    override suspend fun insertProfile(profile: GameProfile) {
        profiles.add(profile)
    }

    override suspend fun deleteProfile(profile: GameProfile) {
        profiles.remove(profile)
    }
}

class FakePresetDao : OptimizationPresetDao {
    private val presets = CopyOnWriteArrayList<OptimizationPreset>()

    override fun getAllPresets(): Flow<List<OptimizationPreset>> = flowOf(presets)

    override suspend fun insertPreset(preset: OptimizationPreset) {
        presets.add(preset)
    }
}
