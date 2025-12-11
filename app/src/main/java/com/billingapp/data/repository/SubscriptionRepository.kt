package com.billingapp.data.repository

import android.util.Log
import com.billingapp.billing.EntitlementStore
import com.billingapp.billing.model.EntitlementState
import com.billingapp.billing.model.SubscriptionTier
import com.billingapp.data.api.SubscriptionApiService
import com.billingapp.data.model.VerifySubscriptionRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SubscriptionRepository @Inject constructor(
    private val apiService: SubscriptionApiService,
    private val entitlementStore: EntitlementStore
) {
    private val tag = "SubscriptionRepository"

    suspend fun verifySubscription(
        purchaseToken: String,
        productId: String,
        packageName: String
    ): Boolean {
        return try {
            val request = VerifySubscriptionRequest(purchaseToken, productId, packageName)
            val response = apiService.verifySubscription(request)
            
            if (response.isValid) {
                val tier = SubscriptionTier.fromProductId(productId)
                val entitlement = EntitlementState(
                    tier = tier,
                    purchaseToken = purchaseToken,
                    isActive = true,
                    expiryTimeMillis = response.expiryTimeMillis,
                    lastVerifiedMillis = System.currentTimeMillis()
                )
                entitlementStore.updateEntitlement(entitlement)
                Log.d(tag, "Subscription verified successfully: $tier")
            }
            
            response.isValid
        } catch (e: Exception) {
            Log.e(tag, "Failed to verify subscription", e)
            false
        }
    }

    suspend fun syncSubscriptionStatus() {
        try {
            val response = apiService.getSubscriptionStatus()
            val tier = SubscriptionTier.fromProductId(response.currentTier)
            val entitlement = EntitlementState(
                tier = tier,
                isActive = response.hasActiveSubscription,
                expiryTimeMillis = response.expiryTimeMillis,
                lastVerifiedMillis = System.currentTimeMillis()
            )
            entitlementStore.updateEntitlement(entitlement)
            Log.d(tag, "Subscription status synced: $tier")
        } catch (e: Exception) {
            Log.e(tag, "Failed to sync subscription status", e)
        }
    }
}
