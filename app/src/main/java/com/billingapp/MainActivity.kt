package com.billingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.billingapp.billing.BillingConnectionState
import com.billingapp.billing.FeatureGate
import com.billingapp.billing.model.SubscriptionTier
import com.billingapp.ui.MainViewModel
import com.billingapp.ui.settings.SettingsScreen
import com.billingapp.ui.theme.BillingAppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BillingAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel = hiltViewModel()) {
    val billingState by viewModel.billingConnectionState.collectAsState()
    val currentTier by viewModel.currentTier.collectAsState()
    val isPremiumFeatureEnabled by viewModel.isPremiumFeatureEnabled.collectAsState()
    val isVpnEnabled by viewModel.isVpnEnabled.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Billing Demo App",
            style = MaterialTheme.typography.headlineMedium
        )

        BillingStatusCard(
            connectionState = billingState,
            currentTier = currentTier
        )

        FeatureGatingDemo(
            isPremiumFeatureEnabled = isPremiumFeatureEnabled,
            isVpnEnabled = isVpnEnabled
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { viewModel.navigateToSettings() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Open Settings")
        }
    }
}

@Composable
fun BillingStatusCard(
    connectionState: BillingConnectionState,
    currentTier: SubscriptionTier
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Billing Status",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Connection:")
                Text(
                    text = connectionState.name,
                    color = when (connectionState) {
                        BillingConnectionState.CONNECTED -> MaterialTheme.colorScheme.primary
                        BillingConnectionState.ERROR -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Current Tier:")
                Text(
                    text = currentTier.name,
                    color = when (currentTier) {
                        SubscriptionTier.FREE -> MaterialTheme.colorScheme.onSurface
                        SubscriptionTier.PRO -> MaterialTheme.colorScheme.primary
                        SubscriptionTier.ELITE -> MaterialTheme.colorScheme.tertiary
                    }
                )
            }
        }
    }
}

@Composable
fun FeatureGatingDemo(
    isPremiumFeatureEnabled: Boolean,
    isVpnEnabled: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Feature Gating",
                style = MaterialTheme.typography.titleMedium
            )

            FeatureRow(
                featureName = "Basic Features",
                isEnabled = true
            )

            FeatureRow(
                featureName = "Premium Skins (PRO)",
                isEnabled = isPremiumFeatureEnabled
            )

            FeatureRow(
                featureName = "VPN Access (PRO)",
                isEnabled = isVpnEnabled
            )

            FeatureRow(
                featureName = "Exclusive Content (ELITE)",
                isEnabled = false
            )
        }
    }
}

@Composable
fun FeatureRow(
    featureName: String,
    isEnabled: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = featureName,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        
        if (isEnabled) {
            AssistChip(
                onClick = {},
                label = { Text("Enabled") }
            )
        } else {
            AssistChip(
                onClick = {},
                label = { Text("Locked") }
            )
        }
    }
}
