package com.billingapp.data.api

import com.billingapp.data.model.TelemetryBatchRequest
import com.billingapp.data.model.TelemetryUploadResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface TelemetryApiService {
    
    @POST("api/v1/telemetry/upload")
    suspend fun uploadTelemetry(@Body request: TelemetryBatchRequest): TelemetryUploadResponse
}
