package com.billingapp.data.api

import com.billingapp.data.model.LoginRequest
import com.billingapp.data.model.LoginResponse
import com.billingapp.data.model.RefreshTokenRequest
import com.billingapp.data.model.RegisterRequest
import com.billingapp.data.model.RegisterResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
    
    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): RegisterResponse
    
    @POST("api/v1/auth/refresh")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): LoginResponse
    
    @POST("api/v1/auth/logout")
    suspend fun logout()
}
