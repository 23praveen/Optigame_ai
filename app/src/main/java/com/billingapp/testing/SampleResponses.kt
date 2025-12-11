package com.billingapp.testing

import com.billingapp.data.model.*

object SampleResponses {
    
    fun createSampleLoginResponse() = LoginResponse(
        accessToken = "sample_access_token_12345",
        refreshToken = "sample_refresh_token_67890",
        userId = "user_123",
        expiresIn = 3600
    )

    fun createSampleGameProfile() = GameProfile(
        id = "profile_1",
        userId = "user_123",
        name = "Player One",
        level = 25,
        experience = 15000,
        achievements = listOf("first_win", "level_10", "master_player"),
        settings = mapOf(
            "sound" to "on",
            "notifications" to "enabled",
            "difficulty" to "hard"
        ),
        createdAt = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000),
        updatedAt = System.currentTimeMillis()
    )

    fun createSampleVpnServerList() = VpnServerListResponse(
        servers = listOf(
            VpnServer(
                id = "vpn_1",
                name = "US East",
                country = "United States",
                countryCode = "US",
                city = "New York",
                ipAddress = "192.168.1.1",
                port = 443,
                protocol = "OpenVPN",
                loadPercentage = 45,
                isPremium = false,
                latencyMs = 25
            ),
            VpnServer(
                id = "vpn_2",
                name = "EU West",
                country = "Germany",
                countryCode = "DE",
                city = "Frankfurt",
                ipAddress = "192.168.2.1",
                port = 443,
                protocol = "WireGuard",
                loadPercentage = 30,
                isPremium = true,
                latencyMs = 50
            ),
            VpnServer(
                id = "vpn_3",
                name = "Asia Pacific",
                country = "Singapore",
                countryCode = "SG",
                city = "Singapore",
                ipAddress = "192.168.3.1",
                port = 443,
                protocol = "OpenVPN",
                loadPercentage = 65,
                isPremium = true,
                latencyMs = 120
            )
        ),
        timestamp = System.currentTimeMillis()
    )

    fun createSampleVerifySubscriptionResponse() = VerifySubscriptionResponse(
        isValid = true,
        subscriptionTier = "pro_subscription",
        expiryTimeMillis = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000),
        autoRenewing = true,
        priceCurrencyCode = "USD",
        priceAmountMicros = 9990000
    )

    fun createSampleSubscriptionStatus() = SubscriptionStatusResponse(
        hasActiveSubscription = true,
        currentTier = "pro_subscription",
        expiryTimeMillis = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000)
    )

    fun createSampleTelemetryUploadResponse() = TelemetryUploadResponse(
        success = true,
        eventsProcessed = 25,
        message = "Events uploaded successfully"
    )

    fun createSampleTelemetryEvent() = TelemetryEvent(
        eventType = "app_launched",
        eventData = mapOf(
            "session_duration" to "120",
            "screen" to "home"
        ),
        timestamp = System.currentTimeMillis(),
        sessionId = "session_123"
    )
}
