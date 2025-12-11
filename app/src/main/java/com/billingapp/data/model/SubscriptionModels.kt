package com.billingapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VerifySubscriptionRequest(
    @SerialName("purchase_token")
    val purchaseToken: String,
    @SerialName("product_id")
    val productId: String,
    @SerialName("package_name")
    val packageName: String
)

@Serializable
data class VerifySubscriptionResponse(
    @SerialName("is_valid")
    val isValid: Boolean,
    @SerialName("subscription_tier")
    val subscriptionTier: String,
    @SerialName("expiry_time_millis")
    val expiryTimeMillis: Long,
    @SerialName("auto_renewing")
    val autoRenewing: Boolean,
    @SerialName("price_currency_code")
    val priceCurrencyCode: String? = null,
    @SerialName("price_amount_micros")
    val priceAmountMicros: Long? = null
)

@Serializable
data class SubscriptionStatusResponse(
    @SerialName("has_active_subscription")
    val hasActiveSubscription: Boolean,
    @SerialName("current_tier")
    val currentTier: String,
    @SerialName("expiry_time_millis")
    val expiryTimeMillis: Long? = null
)
