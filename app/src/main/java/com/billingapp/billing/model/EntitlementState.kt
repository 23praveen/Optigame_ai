package com.billingapp.billing.model

data class EntitlementState(
    val tier: SubscriptionTier = SubscriptionTier.FREE,
    val purchaseToken: String? = null,
    val isActive: Boolean = false,
    val expiryTimeMillis: Long? = null,
    val lastVerifiedMillis: Long = 0L
)
