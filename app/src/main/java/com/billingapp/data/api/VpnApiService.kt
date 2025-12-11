package com.billingapp.data.api

import com.billingapp.data.model.VpnServerListResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface VpnApiService {
    
    @GET("api/v1/vpn/servers")
    suspend fun getVpnServers(
        @Query("country") country: String? = null,
        @Query("include_premium") includePremium: Boolean = true
    ): VpnServerListResponse
}
