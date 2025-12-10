package com.vpnfoundation.data.model

data class VPNCredentials(
    val username: String,
    val password: String,
    val certificatePem: String? = null,
    val keyPem: String? = null,
    val serverId: String
)
