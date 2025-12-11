package com.example.bootstrap.ui.home

import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.WorkManager
import com.example.bootstrap.MainDispatcherRule
import com.example.bootstrap.domain.model.SampleMessage
import com.example.bootstrap.domain.repository.SampleRepository
import com.example.bootstrap.domain.usecase.GetWelcomeMessageUseCase
import com.example.bootstrap.worker.SampleSyncWorker
import io.mockk.any
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val dispatcherRule = MainDispatcherRule()

    private val repository = FakeSampleRepository()
    private val workManager: WorkManager = mockk(relaxed = true)

    @Test
    fun `uiState updates when repository emits`() = runTest {
        val viewModel = HomeViewModel(GetWelcomeMessageUseCase(repository), workManager)

        repository.emit(SampleMessage("Hi", "insight"))
        advanceUntilIdle()

        assertEquals("Hi", viewModel.uiState.value.message)
        assertEquals("insight", viewModel.uiState.value.modelInsight)
    }

    @Test
    fun `schedule background sync toggles flag`() = runTest {
        val viewModel = HomeViewModel(GetWelcomeMessageUseCase(repository), workManager)

        viewModel.scheduleBackgroundSync()

        assertTrue(viewModel.uiState.value.isWorkScheduled)
        verify {
            workManager.enqueueUniquePeriodicWork(
                SampleSyncWorker.UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                any()
            )
        }
    }

    private class FakeSampleRepository : SampleRepository {
        private val flow = MutableStateFlow(SampleMessage("", ""))

        fun emit(message: SampleMessage) {
            flow.value = message
        }

        override fun observeWelcomeMessage(): Flow<SampleMessage> = flow

        override suspend fun refreshWelcomeMessage() {
            // no-op for tests
        }
    }
}
