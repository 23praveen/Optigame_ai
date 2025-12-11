package com.billingapp.data.api

import com.billingapp.data.model.SubscriptionStatusResponse
import com.billingapp.data.model.VerifySubscriptionRequest
import com.billingapp.data.model.VerifySubscriptionResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SubscriptionApiService {
    
    @POST("api/v1/subscriptions/verify")
    suspend fun verifySubscription(@Body request: VerifySubscriptionRequest): VerifySubscriptionResponse
    
    @GET("api/v1/subscriptions/status")
    suspend fun getSubscriptionStatus(): SubscriptionStatusResponse
}
