package com.billingapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.billingapp.data.local.converter.MapConverter
import com.billingapp.data.local.converter.StringListConverter

@Entity(tableName = "game_profiles")
@TypeConverters(StringListConverter::class, MapConverter::class)
data class GameProfileEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val level: Int,
    val experience: Int,
    val achievements: List<String>,
    val settings: Map<String, String>,
    val createdAt: Long,
    val updatedAt: Long,
    val isSynced: Boolean = false,
    val lastSyncedAt: Long? = null
)
