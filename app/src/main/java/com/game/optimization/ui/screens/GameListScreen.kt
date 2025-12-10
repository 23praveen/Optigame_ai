package com.game.optimization.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.game.optimization.data.local.entity.Game
import com.game.optimization.service.GameDetectorService
import com.game.optimization.ui.viewmodel.GameViewModel
import com.game.optimization.util.PermissionUtils

@Composable
fun GameListScreen(viewModel: GameViewModel = viewModel()) {
    val games by viewModel.allGames.collectAsState(initial = emptyList())
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedGame by remember { mutableStateOf<Game?>(null) }

    if (selectedGame != null) {
        GameEditScreen(
            game = selectedGame!!,
            onBack = { selectedGame = null },
            viewModel = viewModel
        )
        return
    }

    // Check permissions
    // Note: State needs to be updated when returning from settings. 
    // This simple implementation checks once on composition.
    val hasUsageStats = remember { PermissionUtils.hasUsageStatsPermission(context) }
    val hasAccessibility = remember { PermissionUtils.isAccessibilityServiceEnabled(context, GameDetectorService::class.java) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Text("+")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            
            if (!hasUsageStats) {
                Button(
                    onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Grant Usage Stats Permission")
                }
            }
            if (!hasAccessibility) {
                 Button(
                    onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)

                ) {
                    Text("Enable Accessibility Service")
                }
            }

            if (uiState is GameViewModel.UiState.Error) {
                Text(
                    text = (uiState as GameViewModel.UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(8.dp)
                )
            }
            
            LazyColumn {
                items(games) { game ->
                    GameItem(game, onClick = { selectedGame = game })
                }
            }
        }
    }

    if (showAddDialog) {
        AddGameDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { pkg, name ->
                viewModel.addManualGame(pkg, name)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun GameItem(game: Game, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = game.displayName, style = MaterialTheme.typography.titleMedium)
            Text(text = game.packageName, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun AddGameDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var packageName by remember { mutableStateOf("") }
    var displayName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Game") },
        text = {
            Column {
                TextField(
                    value = packageName,
                    onValueChange = { packageName = it },
                    label = { Text("Package Name") }
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Display Name") }
                )
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(packageName, displayName) }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
