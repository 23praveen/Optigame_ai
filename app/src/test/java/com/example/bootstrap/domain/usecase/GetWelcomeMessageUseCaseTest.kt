package com.example.bootstrap.domain.usecase

import com.example.bootstrap.domain.model.SampleMessage
import com.example.bootstrap.domain.repository.SampleRepository
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetWelcomeMessageUseCaseTest {

    private val fakeRepository = FakeRepository()
    private val useCase = GetWelcomeMessageUseCase(fakeRepository)

    @Test
    fun `invoke emits current message`() = runTest {
        fakeRepository.emit(SampleMessage("Hello", "insight"))
        val result = useCase().first()
        assertEquals("Hello", result.value)
        assertEquals("insight", result.insight)
    }

    @Test
    fun `refresh delegates to repository`() = runTest {
        useCase.refresh()
        assertTrue(fakeRepository.refreshCount.get() == 1)
    }

    private class FakeRepository : SampleRepository {
        private val flow = MutableStateFlow(SampleMessage("", ""))
        val refreshCount = AtomicInteger(0)

        fun emit(message: SampleMessage) {
            flow.value = message
        }

        override fun observeWelcomeMessage(): Flow<SampleMessage> = flow

        override suspend fun refreshWelcomeMessage() {
            refreshCount.incrementAndGet()
        }
    }
}
