package com.game.optimization.worker

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.game.optimization.data.local.entity.Game
import com.game.optimization.data.repository.GameRepository
import javax.inject.Inject

class GameRefreshWorker(
    context: Context,
    params: WorkerParameters,
    private val repository: GameRepository // In real app, use HiltWorkerFactory
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val pm = applicationContext.packageManager
            val installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            
            val games = installedApps.filter { isGame(it) }.map { appInfo ->
                Game(
                    packageName = appInfo.packageName,
                    displayName = pm.getApplicationLabel(appInfo).toString(),
                    detectedTimestamp = System.currentTimeMillis(),
                    isManuallyAdded = false
                )
            }
            
            repository.addGames(games)
            
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }

    private fun isGame(appInfo: ApplicationInfo): Boolean {
        // "identifies launches from sample list" - maybe we should include sample list here too?
        val sampleGames = listOf("com.example.game", "com.super.game")
        if (appInfo.packageName in sampleGames) return true

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            if (appInfo.category == ApplicationInfo.CATEGORY_GAME) return true
        }
        if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) == ApplicationInfo.FLAG_IS_GAME) return true
        return false
    }
}
