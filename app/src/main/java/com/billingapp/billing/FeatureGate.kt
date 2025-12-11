package com.billingapp.billing

import com.billingapp.billing.model.SubscriptionTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeatureGate @Inject constructor(
    private val entitlementStore: EntitlementStore
) {
    enum class Feature(val requiredTier: SubscriptionTier) {
        BASIC_GAMEPLAY(SubscriptionTier.FREE),
        AD_FREE_EXPERIENCE(SubscriptionTier.PRO),
        CLOUD_SAVES(SubscriptionTier.PRO),
        PREMIUM_SKINS(SubscriptionTier.PRO),
        VPN_ACCESS(SubscriptionTier.PRO),
        ADVANCED_ANALYTICS(SubscriptionTier.ELITE),
        PRIORITY_SUPPORT(SubscriptionTier.ELITE),
        EXCLUSIVE_CONTENT(SubscriptionTier.ELITE),
        UNLIMITED_PROFILES(SubscriptionTier.ELITE)
    }

    fun isFeatureEnabled(feature: Feature): Flow<Boolean> {
        return entitlementStore.entitlementFlow.map { entitlement ->
            when {
                !entitlement.isActive && feature.requiredTier != SubscriptionTier.FREE -> false
                entitlement.tier == SubscriptionTier.ELITE -> true
                entitlement.tier == SubscriptionTier.PRO -> 
                    feature.requiredTier != SubscriptionTier.ELITE
                else -> feature.requiredTier == SubscriptionTier.FREE
            }
        }
    }

    fun getCurrentTier(): Flow<SubscriptionTier> {
        return entitlementStore.entitlementFlow.map { it.tier }
    }

    fun hasActiveSubscription(): Flow<Boolean> {
        return entitlementStore.entitlementFlow.map { it.isActive }
    }
}
