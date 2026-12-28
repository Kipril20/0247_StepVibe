package com.example.stepvibe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.remember
import com.example.stepvibe.data.local.LocalFileHelper
import com.example.stepvibe.data.local.TokenManager
import com.example.stepvibe.data.remote.RetrofitClient
import com.example.stepvibe.ui.navigation.StepVibeNavGraph
import com.example.stepvibe.ui.theme.StepVibeTheme
import com.example.stepvibe.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StepVibeTheme {
                val tokenManager = remember { TokenManager(applicationContext) }
                val apiService = remember { RetrofitClient.create(tokenManager) }
                val fileHelper = remember { LocalFileHelper(applicationContext) }
                val viewModel = remember { MainViewModel(apiService, tokenManager, fileHelper) }

                StepVibeNavGraph(viewModel = viewModel)
            }
        }
    }
}