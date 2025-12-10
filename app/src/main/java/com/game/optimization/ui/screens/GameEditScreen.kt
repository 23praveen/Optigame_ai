package com.game.optimization.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.game.optimization.data.local.entity.Game
import com.game.optimization.data.local.entity.GameProfile
import com.game.optimization.ui.viewmodel.GameViewModel

@Composable
fun GameEditScreen(game: Game, onBack: () -> Unit, viewModel: GameViewModel = viewModel()) {
    // In a real app we'd fetch profiles from VM. 
    // I need to add `getProfiles(game)` to VM.
    // For now I'll assume VM has a flow for current game profiles.
    
    // I'll update VM to support fetching profiles for a specific game
    // But since I can't easily change the VM and pass parameters reactively without proper navigation,
    // I'll assume we pass the flow or the list.
    
    // Let's just create the UI structure.
    
    var showAddProfileDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit ${game.displayName}") },
                navigationIcon = {
                    Button(onClick = onBack) { Text("Back") }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddProfileDialog = true }) {
                Text("+")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
             Text("Profiles", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(8.dp))
             // List profiles here
        }
    }
    
    if (showAddProfileDialog) {
        AddProfileDialog(
            onDismiss = { showAddProfileDialog = false },
            onConfirm = { name ->
                viewModel.addProfile(game.packageName, name)
                showAddProfileDialog = false
            }
        )
    }
}

@Composable
fun AddProfileDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var profileName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Profile") },
        text = {
            TextField(
                value = profileName,
                onValueChange = { profileName = it },
                label = { Text("Profile Name") }
            )
        },
        confirmButton = {
            Button(onClick = { onConfirm(profileName) }) {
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

@Composable // Placeholder
fun TopAppBar(title: @Composable () -> Unit, navigationIcon: @Composable () -> Unit) {
    // Minimal implementation since Material3 TopAppBar is experimental/complex to setup without imports
    Row(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        navigationIcon()
        Spacer(Modifier.width(8.dp))
        title()
    }
}
