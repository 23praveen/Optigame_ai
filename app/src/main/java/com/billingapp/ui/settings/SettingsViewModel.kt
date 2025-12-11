package com.billingapp.ui.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.billingapp.billing.EntitlementStore
import com.billingapp.billing.model.SubscriptionTier
import com.billingapp.data.repository.GameProfileRepository
import com.billingapp.data.repository.SubscriptionRepository
import com.billingapp.data.repository.TelemetryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val currentTier: SubscriptionTier = SubscriptionTier.FREE,
    val isActive: Boolean = false,
    val lastVerified: Long = 0L,
    val lastSyncTime: Long = 0L
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val entitlementStore: EntitlementStore,
    private val subscriptionRepository: SubscriptionRepository,
    private val gameProfileRepository: GameProfileRepository,
    private val telemetryRepository: TelemetryRepository
) : ViewModel() {

    private val tag = "SettingsViewModel"

    private val _lastSyncTime = MutableStateFlow(0L)

    val uiState: StateFlow<SettingsUiState> = combine(
        entitlementStore.entitlementFlow,
        _lastSyncTime
    ) { entitlement, lastSync ->
        SettingsUiState(
            currentTier = entitlement.tier,
            isActive = entitlement.isActive,
            lastVerified = entitlement.lastVerifiedMillis,
            lastSyncTime = lastSync
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun onUpgradeClick() {
        Log.d(tag, "Upgrade clicked")
    }

    fun syncNow() {
        viewModelScope.launch {
            try {
                Log.d(tag, "Manual sync started")
                
                subscriptionRepository.syncSubscriptionStatus()
                gameProfileRepository.syncProfiles()
                gameProfileRepository.syncUnsyncedProfiles()
                telemetryRepository.uploadPendingEvents()
                
                _lastSyncTime.value = System.currentTimeMillis()
                Log.d(tag, "Manual sync completed")
            } catch (e: Exception) {
                Log.e(tag, "Manual sync failed", e)
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            Log.d(tag, "Sign out clicked")
            entitlementStore.clearEntitlement()
        }
    }
}
