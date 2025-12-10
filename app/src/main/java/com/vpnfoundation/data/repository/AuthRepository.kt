package com.vpnfoundation.data.repository

import com.vpnfoundation.data.model.SubscriptionTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepository {
    private val _subscriptionTier = MutableStateFlow(SubscriptionTier.FREE)
    val subscriptionTier: Flow<SubscriptionTier> = _subscriptionTier.asStateFlow()

    suspend fun setSubscriptionTier(tier: SubscriptionTier) {
        _subscriptionTier.value = tier
    }

    fun getCurrentSubscriptionTier(): SubscriptionTier {
        return _subscriptionTier.value
    }

    fun canAccessVPN(): Boolean {
        return _subscriptionTier.value != SubscriptionTier.FREE
    }
}
