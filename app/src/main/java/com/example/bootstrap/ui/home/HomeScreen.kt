package com.example.bootstrap.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.bootstrap.R
import com.example.bootstrap.ui.components.PrimaryButton
import com.example.bootstrap.ui.components.SecondaryButton
import com.example.bootstrap.ui.theme.OptiGameTheme

@Composable
fun HomeRoute(viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onRefresh = viewModel::refresh,
        onScheduleWork = viewModel::scheduleBackgroundSync
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onRefresh: () -> Unit,
    onScheduleWork: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(text = stringResource(id = R.string.home_title)) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors()
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator()
            }

            Text(
                text = uiState.message.ifBlank { stringResource(id = R.string.welcome_message_placeholder) },
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = stringResource(id = R.string.model_insight_label) + ": " + uiState.modelInsight,
                style = MaterialTheme.typography.bodyMedium
            )

            if (uiState.lastUpdatedLabel.isNotBlank()) {
                Text(
                    text = stringResource(id = R.string.last_updated, uiState.lastUpdatedLabel),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            PrimaryButton(
                text = stringResource(id = R.string.refresh_message),
                onClick = onRefresh,
                enabled = !uiState.isLoading,
                modifier = Modifier.fillMaxWidth()
            )

            SecondaryButton(
                text = stringResource(id = R.string.schedule_work),
                onClick = onScheduleWork,
                modifier = Modifier.fillMaxWidth()
            )

            if (uiState.isWorkScheduled) {
                Text(
                    text = stringResource(id = R.string.work_scheduled),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Preview(name = "Dark", showBackground = true)
@Composable
fun HomeScreenPreviewDark() {
    OptiGameTheme(useDarkTheme = true) {
        HomeScreen(
            uiState = HomeUiState(
                message = "Welcome to OptiGame!",
                modelInsight = "TF Lite ready",
                isLoading = false,
                isWorkScheduled = true,
                lastUpdatedLabel = "12:00"
            ),
            onRefresh = {},
            onScheduleWork = {}
        )
    }
}

@Preview(name = "Light", showBackground = true)
@Composable
fun HomeScreenPreviewLight() {
    OptiGameTheme(useDarkTheme = false) {
        HomeScreen(
            uiState = HomeUiState(
                message = "Welcome to OptiGame!",
                modelInsight = "TF Lite ready",
                isLoading = false,
                isWorkScheduled = true,
                lastUpdatedLabel = "12:00"
            ),
            onRefresh = {},
            onScheduleWork = {}
        )
    }
}
