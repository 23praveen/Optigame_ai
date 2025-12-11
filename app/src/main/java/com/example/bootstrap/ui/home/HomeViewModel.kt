package com.example.bootstrap.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.bootstrap.domain.usecase.GetWelcomeMessageUseCase
import com.example.bootstrap.worker.SampleSyncWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getWelcomeMessageUseCase: GetWelcomeMessageUseCase,
    private val workManager: WorkManager
) : ViewModel() {

    private val formatter = DateFormat.getTimeInstance(DateFormat.SHORT)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        observeMessages()
        refresh()
    }

    private fun observeMessages() {
        viewModelScope.launch {
            getWelcomeMessageUseCase().collect { message ->
                _uiState.update {
                    it.copy(
                        message = message.value,
                        modelInsight = message.insight,
                        isLoading = false,
                        lastUpdatedLabel = formatter.format(Date())
                    )
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = runCatching { getWelcomeMessageUseCase.refresh() }
            result.onFailure { throwable ->
                _uiState.update {
                    it.copy(
                        modelInsight = "${it.modelInsight}\n⚠️ ${throwable.message ?: "Refresh failed"}"
                    )
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun scheduleBackgroundSync() {
        val request = PeriodicWorkRequestBuilder<SampleSyncWorker>(12, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        workManager.enqueueUniquePeriodicWork(
            SampleSyncWorker.UNIQUE_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )

        _uiState.update { it.copy(isWorkScheduled = true) }
    }
}
