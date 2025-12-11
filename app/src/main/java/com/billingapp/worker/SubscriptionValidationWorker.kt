package com.billingapp.worker

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.billingapp.billing.BillingManager
import com.billingapp.data.repository.SubscriptionRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class SubscriptionValidationWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val billingManager: BillingManager,
    private val subscriptionRepository: SubscriptionRepository
) : CoroutineWorker(context, params) {

    private val tag = "SubscriptionValidationWorker"

    override suspend fun doWork(): Result {
        return try {
            Log.d(tag, "Starting subscription validation")
            
            billingManager.queryPurchases()
            
            subscriptionRepository.syncSubscriptionStatus()
            
            Log.d(tag, "Subscription validation completed successfully")
            Result.success()
        } catch (e: Exception) {
            Log.e(tag, "Subscription validation failed", e)
            Result.retry()
        }
    }
}
