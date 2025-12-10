package com.vpnfoundation.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vpnfoundation.data.model.ConnectionState
import com.vpnfoundation.data.model.VPNServer
import com.vpnfoundation.data.model.SubscriptionTier
import com.vpnfoundation.data.repository.AuthRepository
import com.vpnfoundation.data.repository.VPNRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory

class VPNViewModel(
    private val vpnRepository: VPNRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val logger = LoggerFactory.getLogger("VPNViewModel")

    val servers = vpnRepository.getServers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val connectionState = vpnRepository.connectionState
        .stateIn(viewModelScope, SharingStarted.Lazily, ConnectionState.Disconnected)

    val selectedServer = vpnRepository.selectedServer
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val subscriptionTier: StateFlow<SubscriptionTier> = authRepository.subscriptionTier
        .stateIn(viewModelScope, SharingStarted.Lazily, SubscriptionTier.FREE)

    fun loadServers() {
        viewModelScope.launch {
            vpnRepository.loadServers()
            logger.info("Servers loaded")
        }
    }

    fun selectServer(server: VPNServer) {
        viewModelScope.launch {
            logger.info("Server selected: ${server.displayName}")
        }
    }

    fun connect(server: VPNServer) {
        viewModelScope.launch {
            logger.info("Attempting to connect to ${server.displayName}")
            val result = vpnRepository.connect(server)
            result.onSuccess {
                logger.info("Connected successfully")
            }.onFailure { e ->
                logger.error("Connection failed", e)
            }
        }
    }

    fun disconnect() {
        viewModelScope.launch {
            logger.info("Attempting to disconnect")
            val result = vpnRepository.disconnect()
            result.onSuccess {
                logger.info("Disconnected successfully")
            }.onFailure { e ->
                logger.error("Disconnection failed", e)
            }
        }
    }
}
