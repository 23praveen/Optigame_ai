package com.billingapp.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.billingapp.billing.BillingConnectionState
import com.billingapp.billing.BillingManager
import com.billingapp.billing.FeatureGate
import com.billingapp.billing.model.SubscriptionTier
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val billingManager: BillingManager,
    private val featureGate: FeatureGate
) : ViewModel() {

    private val tag = "MainViewModel"

    val billingConnectionState: StateFlow<BillingConnectionState> = 
        billingManager.connectionState.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BillingConnectionState.DISCONNECTED
        )

    val currentTier: StateFlow<SubscriptionTier> = 
        featureGate.getCurrentTier().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SubscriptionTier.FREE
        )

    val isPremiumFeatureEnabled: StateFlow<Boolean> = 
        featureGate.isFeatureEnabled(FeatureGate.Feature.PREMIUM_SKINS).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val isVpnEnabled: StateFlow<Boolean> = 
        featureGate.isFeatureEnabled(FeatureGate.Feature.VPN_ACCESS).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    fun navigateToSettings() {
        Log.d(tag, "Navigate to settings")
    }
}
