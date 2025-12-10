package com.vpnfoundation.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "vpn_servers")
data class VPNServer(
    @PrimaryKey
    val id: String,
    val name: String,
    val country: String,
    val city: String,
    val protocol: String = "WireGuard",
    val address: String,
    val port: Int,
    val latitude: Double,
    val longitude: Double,
    val latency: Int? = null,
    val isOnline: Boolean = true,
    val lastLatencyUpdate: Long = 0L,
    val sortIndex: Int = 0
) {
    val displayName: String
        get() = "$city, $country"
}
