package com.billingapp.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.billingapp.data.repository.GameProfileRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ProfileSyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val gameProfileRepository: GameProfileRepository
) : CoroutineWorker(context, params) {

    private val tag = "ProfileSyncWorker"

    override suspend fun doWork(): Result {
        return try {
            Log.d(tag, "Starting profile sync")
            
            gameProfileRepository.syncProfiles()
            
            gameProfileRepository.syncUnsyncedProfiles()
            
            Log.d(tag, "Profile sync completed successfully")
            Result.success()
        } catch (e: Exception) {
            Log.e(tag, "Profile sync failed", e)
            Result.retry()
        }
    }
}
