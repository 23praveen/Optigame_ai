package com.billingapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GameProfile(
    @SerialName("id")
    val id: String,
    @SerialName("user_id")
    val userId: String,
    @SerialName("name")
    val name: String,
    @SerialName("level")
    val level: Int = 1,
    @SerialName("experience")
    val experience: Int = 0,
    @SerialName("achievements")
    val achievements: List<String> = emptyList(),
    @SerialName("settings")
    val settings: Map<String, String> = emptyMap(),
    @SerialName("created_at")
    val createdAt: Long,
    @SerialName("updated_at")
    val updatedAt: Long
)

@Serializable
data class CreateGameProfileRequest(
    @SerialName("name")
    val name: String,
    @SerialName("settings")
    val settings: Map<String, String> = emptyMap()
)

@Serializable
data class UpdateGameProfileRequest(
    @SerialName("name")
    val name: String? = null,
    @SerialName("level")
    val level: Int? = null,
    @SerialName("experience")
    val experience: Int? = null,
    @SerialName("achievements")
    val achievements: List<String>? = null,
    @SerialName("settings")
    val settings: Map<String, String>? = null
)

@Serializable
data class GameProfilesResponse(
    @SerialName("profiles")
    val profiles: List<GameProfile>
)
