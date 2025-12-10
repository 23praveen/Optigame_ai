package com.vpnfoundation.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vpnfoundation.data.model.ConnectionState
import com.vpnfoundation.data.model.VPNServer
import com.vpnfoundation.data.model.SubscriptionTier
import com.vpnfoundation.ui.viewmodel.VPNViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun VPNScreen(
    viewModel: VPNViewModel = koinViewModel()
) {
    val servers by viewModel.servers.collectAsState(initial = emptyList())
    val connectionState by viewModel.connectionState.collectAsState(initial = ConnectionState.Disconnected)
    val selectedServer by viewModel.selectedServer.collectAsState(initial = null)
    val subscriptionTier by viewModel.subscriptionTier.collectAsState(initial = SubscriptionTier.FREE)

    LaunchedEffect(Unit) {
        viewModel.loadServers()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Header
        Text(
            "VPN",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            "Select a server and connect",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Connection Status Card
        ConnectionStatusCard(connectionState, selectedServer)

        Spacer(modifier = Modifier.height(24.dp))

        // Subscription Check
        if (subscriptionTier == SubscriptionTier.FREE) {
            SubscriptionGate()
        } else {
            // Server List
            Text(
                "Available Servers",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(servers) { server ->
                    ServerItem(
                        server = server,
                        isSelected = server.id == selectedServer?.id,
                        isConnected = connectionState is ConnectionState.Connected && 
                                     (connectionState as ConnectionState.Connected).server.id == server.id,
                        onSelect = { viewModel.selectServer(server) }
                    )
                }
            }

            // Connect/Disconnect Button
            Spacer(modifier = Modifier.height(16.dp))
            ConnectionButton(
                connectionState = connectionState,
                selectedServer = selectedServer,
                onConnect = { selectedServer?.let { viewModel.connect(it) } },
                onDisconnect = { viewModel.disconnect() }
            )
        }
    }
}

@Composable
fun ConnectionStatusCard(
    connectionState: ConnectionState,
    selectedServer: VPNServer?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            when (connectionState) {
                is ConnectionState.Disconnected -> {
                    Text(
                        "Disconnected",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray
                    )
                }
                is ConnectionState.Connecting -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .height(24.dp),
                            strokeWidth = 2.dp
                        )
                        Text(
                            "Connecting...",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                is ConnectionState.Connected -> {
                    Text(
                        "Connected",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Green
                    )
                    Text(
                        connectionState.server.displayName,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                is ConnectionState.Disconnecting -> {
                    Text(
                        "Disconnecting",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                is ConnectionState.Error -> {
                    Text(
                        "Failed to connect",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Red
                    )
                }
            }
        }
    }
}

@Composable
fun ServerItem(
    server: VPNServer,
    isSelected: Boolean,
    isConnected: Boolean,
    onSelect: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clickable { onSelect() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    server.displayName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    server.protocol,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            // Latency Badge
            if (server.latency != null) {
                Card(
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .background(
                            if (server.latency!! < 50) Color.Green
                            else if (server.latency!! < 100) Color.Yellow
                            else Color.Red,
                            shape = RoundedCornerShape(4.dp)
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (server.latency!! < 50) Color.Green
                        else if (server.latency!! < 100) Color.Yellow
                        else Color.Red
                    ),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        "${server.latency}ms",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            } else {
                Text(
                    "Measuring...",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            if (isConnected) {
                Text(
                    "✓",
                    fontSize = 18.sp,
                    color = Color.Green,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun ConnectionButton(
    connectionState: ConnectionState,
    selectedServer: VPNServer?,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit
) {
    when (connectionState) {
        is ConnectionState.Disconnected -> {
            Button(
                onClick = onConnect,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = selectedServer != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "Connect",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        is ConnectionState.Connecting,
        is ConnectionState.Connected -> {
            Button(
                onClick = onDisconnect,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Red
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "Disconnect",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        else -> {
            Button(
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = false,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "Disconnect",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun SubscriptionGate() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.9f))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Upgrade to Premium",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                Text(
                    "VPN is only available for premium members",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                Button(
                    onClick = {},
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Upgrade Now")
                }
            }
        }
    }
}
