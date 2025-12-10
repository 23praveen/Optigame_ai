package com.game.optimization.service

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.game.optimization.data.repository.GameRepository
import com.game.optimization.data.local.entity.Game
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.util.Log

class GameDetectorService : AccessibilityService() {

    @Inject
    lateinit var repository: GameRepository

    private val scope = CoroutineScope(Dispatchers.IO)
    private val sampleGames = listOf("com.example.game", "com.super.game", "com.mojang.minecraftpe")

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            
            if (isGame(packageName)) {
                Log.d("GameDetector", "Game detected: $packageName")
                handleGameDetected(packageName)
            }
        }
    }

    override fun onInterrupt() {
        // Handle interruption
    }

    private fun isGame(packageName: String): Boolean {
        if (packageName in sampleGames) return true
        
        try {
            val appInfo = packageManager.getApplicationInfo(packageName, 0)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                if (appInfo.category == ApplicationInfo.CATEGORY_GAME) return true
            }
            if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) == ApplicationInfo.FLAG_IS_GAME) return true
        } catch (e: PackageManager.NameNotFoundException) {
            return false
        }
        return false
    }

    private fun handleGameDetected(packageName: String) {
        scope.launch {
            val existing = repository.getGame(packageName)
            if (existing == null) {
                val label = try {
                    packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0)).toString()
                } catch (e: Exception) {
                    packageName
                }
                
                repository.addGame(Game(
                    packageName = packageName,
                    displayName = label,
                    detectedTimestamp = System.currentTimeMillis(),
                    isManuallyAdded = false
                ))
            } else {
                // Update timestamp or usage count if needed
                // For now, we just ensure it persists locally as per requirements
            }
        }
    }
}
