package com.billingapp.billing.model

enum class SubscriptionTier(val productId: String) {
    FREE("free"),
    PRO("pro_subscription"),
    ELITE("elite_subscription");

    companion object {
        fun fromProductId(productId: String?): SubscriptionTier {
            return when (productId) {
                PRO.productId -> PRO
                ELITE.productId -> ELITE
                else -> FREE
            }
        }
    }
}
