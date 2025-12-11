package com.example.bootstrap.domain.usecase

import com.example.bootstrap.domain.model.SampleMessage
import com.example.bootstrap.domain.repository.SampleRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWelcomeMessageUseCase @Inject constructor(
    private val repository: SampleRepository
) {
    operator fun invoke(): Flow<SampleMessage> = repository.observeWelcomeMessage()

    suspend fun refresh() = repository.refreshWelcomeMessage()
}
