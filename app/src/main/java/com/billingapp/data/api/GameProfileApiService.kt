package com.billingapp.data.api

import com.billingapp.data.model.CreateGameProfileRequest
import com.billingapp.data.model.GameProfile
import com.billingapp.data.model.GameProfilesResponse
import com.billingapp.data.model.UpdateGameProfileRequest
import retrofit2.http.*

interface GameProfileApiService {
    
    @GET("api/v1/profiles")
    suspend fun getProfiles(): GameProfilesResponse
    
    @GET("api/v1/profiles/{profileId}")
    suspend fun getProfile(@Path("profileId") profileId: String): GameProfile
    
    @POST("api/v1/profiles")
    suspend fun createProfile(@Body request: CreateGameProfileRequest): GameProfile
    
    @PUT("api/v1/profiles/{profileId}")
    suspend fun updateProfile(
        @Path("profileId") profileId: String,
        @Body request: UpdateGameProfileRequest
    ): GameProfile
    
    @DELETE("api/v1/profiles/{profileId}")
    suspend fun deleteProfile(@Path("profileId") profileId: String)
}
