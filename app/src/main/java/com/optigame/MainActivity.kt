package com.optigame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.optigame.ui.AppScaffold
import com.optigame.ui.theme.OptiGameTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OptiGameTheme {
                OptiGameApp()
            }
        }
    }
}

@Composable
fun OptiGameApp() {
    val navController = rememberNavController()
    AppScaffold(navController = navController)
}
