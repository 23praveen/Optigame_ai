package com.example.optigame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import dagger.hilt.android.AndroidEntryPoint
import com.example.optigame.viewmodel.GameViewModel

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    
    private val gameViewModel: GameViewModel by viewModels()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // For now, just trigger data loading to prove DI is working
        gameViewModel.loadGames()
    }
}