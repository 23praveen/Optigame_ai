package com.billingapp.testing

import android.util.Log
import com.billingapp.billing.EntitlementStore
import com.billingapp.billing.model.EntitlementState
import com.billingapp.billing.model.SubscriptionTier
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockPurchaseHelper @Inject constructor(
    private val entitlementStore: EntitlementStore
) {
    private val tag = "MockPurchaseHelper"

    suspend fun simulateProPurchase() {
        Log.d(tag, "Simulating PRO subscription purchase")
        val entitlement = EntitlementState(
            tier = SubscriptionTier.PRO,
            purchaseToken = "mock_pro_token_${System.currentTimeMillis()}",
            isActive = true,
            expiryTimeMillis = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000),
            lastVerifiedMillis = System.currentTimeMillis()
        )
        entitlementStore.updateEntitlement(entitlement)
        Log.d(tag, "Mock PRO purchase completed")
    }

    suspend fun simulateElitePurchase() {
        Log.d(tag, "Simulating ELITE subscription purchase")
        val entitlement = EntitlementState(
            tier = SubscriptionTier.ELITE,
            purchaseToken = "mock_elite_token_${System.currentTimeMillis()}",
            isActive = true,
            expiryTimeMillis = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000),
            lastVerifiedMillis = System.currentTimeMillis()
        )
        entitlementStore.updateEntitlement(entitlement)
        Log.d(tag, "Mock ELITE purchase completed")
    }

    suspend fun clearPurchase() {
        Log.d(tag, "Clearing subscription")
        entitlementStore.clearEntitlement()
        Log.d(tag, "Subscription cleared")
    }
}
