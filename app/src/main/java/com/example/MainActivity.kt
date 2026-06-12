package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.example.ui.screens.SoundFiMainScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.SoundFiViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Initialize SoundFi ViewModel
        val viewModel = ViewModelProvider(this)[SoundFiViewModel::class.java]

        setContent {
            MyApplicationTheme {
                SoundFiMainScreen(viewModel = viewModel)
            }
        }
    }
}
