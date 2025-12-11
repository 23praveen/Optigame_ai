package com.example.bootstrap.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sample_messages")
data class SampleEntity(
    @PrimaryKey val id: Int = SINGLE_ROW_ID,
    val content: String
) {
    companion object {
        const val SINGLE_ROW_ID: Int = 0
    }
}
