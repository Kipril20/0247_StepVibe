package com.example.stepvibe.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.stepvibe.util.NotificationHelper
import com.example.stepvibe.viewmodel.MainViewModel
import com.example.stepvibe.viewmodel.UiState

@Composable
fun LoginScreen(
    uiState: UiState,
    onLogin: (String, String) -> Unit,
    onGoRegister: () -> Unit,
    onClearMessage: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("StepVibe", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text("Masuk ke akun pelacak langkahmu", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it; onClearMessage() },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it; onClearMessage() },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = { onLogin(email, password) },
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (uiState.isLoading) "Memproses..." else "Login")
        }
        TextButton(onClick = onGoRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Belum punya akun? Daftar")
        }

        uiState.errorMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun RegisterScreen(
    uiState: UiState,
    onRegister: (String, String, String, Double, Double) -> Unit,
    onBackLogin: () -> Unit,
    onClearMessage: () -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var tinggi by remember { mutableStateOf("165") }
    var berat by remember { mutableStateOf("60") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Daftar Akun StepVibe", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(value = nama, onValueChange = { nama = it; onClearMessage() }, label = { Text("Nama") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password (min. 8)") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = tinggi, onValueChange = { tinggi = it }, label = { Text("Tinggi (cm)") }, modifier = Modifier.weight(1f))
            OutlinedTextField(value = berat, onValueChange = { berat = it }, label = { Text("Berat (kg)") }, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                onRegister(
                    nama,
                    email,
                    password,
                    tinggi.toDoubleOrNull() ?: 165.0,
                    berat.toDoubleOrNull() ?: 60.0
                )
            },
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Daftar")
        }
        TextButton(onClick = onBackLogin, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Kembali ke Login")
        }

        uiState.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
fun DashboardScreen(viewModel: MainViewModel, uiState: UiState) {
    var search by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var tanggal by remember { mutableStateOf("2026-12-25") }
    var langkah by remember { mutableStateOf("8000") }
    var catatan by remember { mutableStateOf("") }

    val totalLangkah = uiState.stepLogs.sumOf { it.jumlahLangkah }
    val target = uiState.profile?.targetLangkah ?: 10000
    val progress = (totalLangkah.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Langkah")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Halo, ${uiState.userName.ifBlank { "Pengguna" }}", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Total Langkah: $totalLangkah / $target")
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Cari tanggal / catatan") },
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = { viewModel.loadStepLogs(search) }) {
                    Text("Cari")
                }
            }
            Spacer(Modifier.height(12.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.stepLogs, key = { it.idLog }) { log ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${log.tanggal} • ${log.jumlahLangkah} langkah", style = MaterialTheme.typography.titleSmall)
                                Text("${log.jarakKm} km • ${log.kaloriTerbakar} kkal")
                                if (!log.catatan.isNullOrBlank()) Text(log.catatan, style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.deleteStepLog(log.idLog) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Catat Langkah Harian") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = tanggal, onValueChange = { tanggal = it }, label = { Text("Tanggal (YYYY-MM-DD)") })
                    OutlinedTextField(value = langkah, onValueChange = { langkah = it }, label = { Text("Jumlah Langkah") })
                    OutlinedTextField(value = catatan, onValueChange = { catatan = it }, label = { Text("Catatan") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val steps = langkah.toIntOrNull() ?: 0
                    if (steps > 0) {
                        viewModel.addStepLog(tanggal, steps, catatan)
                        showAddDialog = false
                    }
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
fun ReminderScreen(viewModel: MainViewModel, uiState: UiState) {
    val context = LocalContext.current
    var judul by remember { mutableStateOf("") }
    var waktu by remember { mutableStateOf("07:00:00") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Pengingat Harian", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(value = judul, onValueChange = { judul = it }, label = { Text("Judul Pengingat") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = waktu, onValueChange = { waktu = it }, label = { Text("Waktu (HH:mm:ss)") }, modifier = Modifier.weight(1f))
            Button(onClick = {
                if (judul.isNotBlank()) {
                    viewModel.addReminder(judul.trim(), waktu.trim(), "Setiap Hari")
                    judul = ""
                }
            }) { Text("Tambah") }
        }
        Spacer(Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(uiState.reminders, key = { it.idReminder }) { item ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.judul, style = MaterialTheme.typography.titleSmall)
                            Text("${item.waktuPengingat} • ${item.hariAktif}")
                        }
                        Switch(
                            checked = item.isActive == 1,
                            onCheckedChange = { viewModel.toggleReminder(item) }
                        )
                        IconButton(onClick = {
                            NotificationHelper.showReminderNotification(context, item.judul, item.waktuPengingat)
                        }) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = "Tes Notifikasi")
                        }
                        IconButton(onClick = { viewModel.deleteReminder(item.idReminder) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BadgeScreen(viewModel: MainViewModel, uiState: UiState) {
    val isAdmin = uiState.userRole == "admin"
    var nama by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var syarat by remember { mutableStateOf("10000") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            if (isAdmin) "Master Lencana (Admin)" else "Katalog Lencana",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(Modifier.height(8.dp))

        if (isAdmin) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Lencana") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = { Text("Deskripsi") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = syarat, onValueChange = { syarat = it }, label = { Text("Syarat Langkah") }, modifier = Modifier.fillMaxWidth())
                    Button(onClick = {
                        val reqSteps = syarat.toIntOrNull() ?: 10000
                        if (nama.isNotBlank() && deskripsi.isNotBlank()) {
                            viewModel.addBadge(nama.trim(), deskripsi.trim(), reqSteps)
                            nama = ""
                            deskripsi = ""
                        }
                    }) { Text("Simpan Lencana") }
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(uiState.badges, key = { it.idBadge }) { badge ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(badge.namaBadge, style = MaterialTheme.typography.titleSmall)
                            Text(badge.deskripsi)
                            Text("Target: ${badge.syaratLangkah} langkah", style = MaterialTheme.typography.bodySmall)
                        }
                        if (isAdmin) {
                            IconButton(onClick = { viewModel.deleteBadge(badge.idBadge) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus Lencana")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReportScreen(viewModel: MainViewModel, uiState: UiState) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Laporan Internal Storage (.csv)", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Button(onClick = { viewModel.exportCsvReport() }) {
            Text("Ekspor CSV dari Riwayat Langkah")
        }
        Spacer(Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(uiState.reportFiles) { file ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { viewModel.selectReport(file) }
                ) {
                    Text(file.name, modifier = Modifier.padding(12.dp))
                }
            }
        }

        if (uiState.selectedReportContent.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Surface(tonalElevation = 2.dp, modifier = Modifier.fillMaxWidth().heightIn(max = 180.dp)) {
                Text(uiState.selectedReportContent, modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun ProfileScreen(viewModel: MainViewModel, uiState: UiState, onLogout: () -> Unit) {
    val profile = uiState.profile
    var nama by remember(profile) { mutableStateOf(profile?.nama ?: "") }
    var tinggi by remember(profile) { mutableStateOf((profile?.tinggiBadan ?: 165.0).toString()) }
    var berat by remember(profile) { mutableStateOf((profile?.beratBadan ?: 60.0).toString()) }
    var target by remember(profile) { mutableStateOf((profile?.targetLangkah ?: 10000).toString()) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Profil & Target (${uiState.userRole})", style = MaterialTheme.typography.titleLarge)
        OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = tinggi, onValueChange = { tinggi = it }, label = { Text("Tinggi Badan (cm)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = berat, onValueChange = { berat = it }, label = { Text("Berat Badan (kg)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target Langkah Harian") }, modifier = Modifier.fillMaxWidth())

        Button(
            onClick = {
                viewModel.updateProfile(
                    nama = nama.trim(),
                    tinggi = tinggi.toDoubleOrNull() ?: 165.0,
                    berat = berat.toDoubleOrNull() ?: 60.0,
                    targetLangkah = target.toIntOrNull() ?: 10000
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Simpan Profil") }

        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Logout")
        }

        uiState.successMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
    }
}