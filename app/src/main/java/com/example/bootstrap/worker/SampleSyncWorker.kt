package com.example.bootstrap.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.bootstrap.domain.repository.SampleRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SampleSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val repository: SampleRepository
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return runCatching { repository.refreshWelcomeMessage() }
            .fold(
                onSuccess = { Result.success() },
                onFailure = { Result.retry() }
            )
    }

    companion object {
        const val UNIQUE_NAME = "sample_sync_worker"
    }
}
