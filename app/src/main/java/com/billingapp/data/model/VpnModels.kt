package com.billingapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VpnServer(
    @SerialName("id")
    val id: String,
    @SerialName("name")
    val name: String,
    @SerialName("country")
    val country: String,
    @SerialName("country_code")
    val countryCode: String,
    @SerialName("city")
    val city: String,
    @SerialName("ip_address")
    val ipAddress: String,
    @SerialName("port")
    val port: Int,
    @SerialName("protocol")
    val protocol: String,
    @SerialName("load_percentage")
    val loadPercentage: Int,
    @SerialName("is_premium")
    val isPremium: Boolean = false,
    @SerialName("latency_ms")
    val latencyMs: Int? = null
)

@Serializable
data class VpnServerListResponse(
    @SerialName("servers")
    val servers: List<VpnServer>,
    @SerialName("timestamp")
    val timestamp: Long
)
