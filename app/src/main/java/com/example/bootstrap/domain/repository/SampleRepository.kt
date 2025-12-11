package com.example.bootstrap.domain.repository

import com.example.bootstrap.domain.model.SampleMessage
import kotlinx.coroutines.flow.Flow

interface SampleRepository {
    fun observeWelcomeMessage(): Flow<SampleMessage>
    suspend fun refreshWelcomeMessage()
}
