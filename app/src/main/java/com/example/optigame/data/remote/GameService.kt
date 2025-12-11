package com.example.optigame.data.remote

import com.example.optigame.data.model.Game
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface GameService {
    @GET("games")
    suspend fun getAllGames(): Response<List<Game>>
    
    @GET("games/{gameId}")
    suspend fun getGameById(@Path("gameId") gameId: String): Response<Game>
}