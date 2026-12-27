package com.example.stepvibe.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stepvibe.data.local.LocalFileHelper
import com.example.stepvibe.data.local.TokenManager
import com.example.stepvibe.data.model.*
import com.example.stepvibe.data.remote.ApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.io.File

data class UiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val userRole: String = "user",
    val userName: String = "",
    val profile: User? = null,
    val stepLogs: List<StepLog> = emptyList(),
    val reminders: List<DailyReminder> = emptyList(),
    val badges: List<AchievementBadge> = emptyList(),
    val reportFiles: List<File> = emptyList(),
    val selectedReportContent: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
)
