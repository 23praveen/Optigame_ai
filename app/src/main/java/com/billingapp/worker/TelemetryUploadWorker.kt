package com.billingapp.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.billingapp.data.repository.TelemetryRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class TelemetryUploadWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val telemetryRepository: TelemetryRepository
) : CoroutineWorker(context, params) {

    private val tag = "TelemetryUploadWorker"

    override suspend fun doWork(): Result {
        return try {
            Log.d(tag, "Starting telemetry upload")
            
            val success = telemetryRepository.uploadPendingEvents()
            
            if (success) {
                Log.d(tag, "Telemetry upload completed successfully")
                Result.success()
            } else {
                Log.w(tag, "Telemetry upload failed, will retry")
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e(tag, "Telemetry upload error", e)
            Result.retry()
        }
    }
}
