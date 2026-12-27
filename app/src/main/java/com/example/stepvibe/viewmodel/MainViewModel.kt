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

class MainViewModel(
    private val api: ApiService,
    private val tokenManager: TokenManager,
    private val fileHelper: LocalFileHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val token = tokenManager.accessToken.firstOrNull()
            val role = tokenManager.userRole.firstOrNull() ?: "user"
            val name = tokenManager.userName.firstOrNull() ?: ""
            if (!token.isNullOrBlank()) {
                _uiState.value = _uiState.value.copy(
                    isLoggedIn = true,
                    userRole = role,
                    userName = name
                )
                refreshAllData()
            } else {
                refreshLocalReports()
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api.login(LoginRequest(email.trim(), password))
                val auth = res.body()?.data
                if (res.isSuccessful && auth != null) {
                    tokenManager.saveSession(
                        access = auth.accessToken,
                        refresh = auth.refreshToken,
                        role = auth.user.role,
                        name = auth.user.nama
                    )
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        isLoggedIn = true,
                        userRole = auth.user.role,
                        userName = auth.user.nama,
                        profile = auth.user,
                        successMessage = "Login berhasil"
                    )
                    refreshAllData()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.body()?.message ?: "Login gagal"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Gagal terhubung ke server"
                )
            }
        }
    }

    fun register(
        nama: String,
        email: String,
        password: String,
        tinggiBadan: Double,
        beratBadan: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val res = api.register(
                    RegisterRequest(
                        nama = nama.trim(),
                        email = email.trim(),
                        password = password,
                        tinggiBadan = tinggiBadan,
                        beratBadan = beratBadan
                    )
                )
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        successMessage = "Registrasi berhasil, silakan login"
                    )
                    onSuccess()
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = res.body()?.message ?: "Registrasi gagal"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Gagal mendaftar"
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            tokenManager.clearSession()
            _uiState.value = UiState(reportFiles = fileHelper.listReportFiles())
        }
    }

    fun refreshAllData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                api.getProfile().body()?.data?.let { user ->
                    _uiState.value = _uiState.value.copy(
                        profile = user,
                        userRole = user.role,
                        userName = user.nama
                    )
                }
                loadStepLogs()
                loadReminders()
                loadBadges()
                refreshLocalReports()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            } finally {
                _uiState.value = _uiState.value.copy(isLoading = false)
            }
        }
    }

    fun loadStepLogs(query: String? = null) {
        viewModelScope.launch {
            try {
                val res = api.getStepLogs(query = query?.takeIf { it.isNotBlank() })
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(stepLogs = res.body()?.data.orEmpty())
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun addStepLog(tanggal: String, langkah: Int, catatan: String) {
        viewModelScope.launch {
            try {
                val res = api.createStepLog(
                    StepLog(tanggal = tanggal, jumlahLangkah = langkah, catatan = catatan)
                )
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(successMessage = "Catatan langkah ditambahkan")
                    loadStepLogs()
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = res.body()?.message ?: "Gagal menambah catatan"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun updateStepLog(id: Int, tanggal: String, langkah: Int, catatan: String) {
        viewModelScope.launch {
            try {
                val res = api.updateStepLog(
                    id,
                    StepLog(idLog = id, tanggal = tanggal, jumlahLangkah = langkah, catatan = catatan)
                )
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(successMessage = "Catatan langkah diperbarui")
                    loadStepLogs()
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = res.body()?.message ?: "Gagal memperbarui catatan"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun deleteStepLog(id: Int) {
        viewModelScope.launch {
            try {
                val res = api.deleteStepLog(id)
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(successMessage = "Catatan langkah dihapus")
                    loadStepLogs()
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun loadReminders(query: String? = null) {
        viewModelScope.launch {
            try {
                val res = api.getReminders(query?.takeIf { it.isNotBlank() })
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(reminders = res.body()?.data.orEmpty())
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun addReminder(judul: String, waktu: String, hariAktif: String) {
        viewModelScope.launch {
            try {
                val res = api.createReminder(
                    DailyReminder(judul = judul, waktuPengingat = waktu, hariAktif = hariAktif, isActive = 1)
                )
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(successMessage = "Pengingat ditambahkan")
                    loadReminders()
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun toggleReminder(reminder: DailyReminder) {
        viewModelScope.launch {
            try {
                val updated = reminder.copy(isActive = if (reminder.isActive == 1) 0 else 1)
                val res = api.updateReminder(reminder.idReminder, updated)
                if (res.isSuccessful) loadReminders()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun deleteReminder(id: Int) {
        viewModelScope.launch {
            try {
                val res = api.deleteReminder(id)
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(successMessage = "Pengingat dihapus")
                    loadReminders()
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun loadBadges(query: String? = null) {
        viewModelScope.launch {
            try {
                val res = api.getBadges(query?.takeIf { it.isNotBlank() })
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(badges = res.body()?.data.orEmpty())
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun addBadge(nama: String, deskripsi: String, syaratLangkah: Int) {
        viewModelScope.launch {
            try {
                val res = api.createBadge(
                    AchievementBadge(namaBadge = nama, deskripsi = deskripsi, syaratLangkah = syaratLangkah)
                )
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(successMessage = "Lencana ditambahkan")
                    loadBadges()
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = res.body()?.message ?: "Khusus Admin"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun deleteBadge(id: Int) {
        viewModelScope.launch {
            try {
                val res = api.deleteBadge(id)
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(successMessage = "Lencana dihapus")
                    loadBadges()
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun updateProfile(nama: String, tinggi: Double, berat: Double, targetLangkah: Int) {
        viewModelScope.launch {
            try {
                val current = _uiState.value.profile ?: User()
                val updated = current.copy(
                    nama = nama,
                    tinggiBadan = tinggi,
                    beratBadan = berat,
                    targetLangkah = targetLangkah
                )
                val res = api.updateProfile(updated)
                if (res.isSuccessful) {
                    _uiState.value = _uiState.value.copy(
                        profile = updated,
                        userName = nama,
                        successMessage = "Profil diperbarui"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(errorMessage = e.localizedMessage)
            }
        }
    }

    fun exportCsvReport() {
        val file = fileHelper.exportStepLogsToCsv(_uiState.value.stepLogs)
        _uiState.value = _uiState.value.copy(
            reportFiles = fileHelper.listReportFiles(),
            selectedReportContent = fileHelper.readFileContent(file),
            successMessage = "Laporan tersimpan: ${file.name}"
        )
    }

    fun selectReport(file: File) {
        _uiState.value = _uiState.value.copy(selectedReportContent = fileHelper.readFileContent(file))
    }

    private fun refreshLocalReports() {
        _uiState.value = _uiState.value.copy(reportFiles = fileHelper.listReportFiles())
    }
}