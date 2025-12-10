package com.example.bootstrap.data.remote.api

import com.example.bootstrap.data.remote.model.SampleResponse
import retrofit2.http.GET

interface SampleApi {
    @GET("message.json")
    suspend fun fetchMessage(): SampleResponse
}
