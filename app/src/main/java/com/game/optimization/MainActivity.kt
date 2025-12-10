package com.game.optimization

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.ExistingWorkPolicy
import com.game.optimization.ui.screens.GameListScreen
import com.game.optimization.worker.GameRefreshWorker
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Schedule game refresh
        val request = OneTimeWorkRequestBuilder<GameRefreshWorker>().build()
        WorkManager.getInstance(this).enqueueUniqueWork(
            "GameRefresh",
            ExistingWorkPolicy.KEEP,
            request
        )

        setContent {
            MaterialTheme {
                GameListScreen()
            }
        }
    }
}
