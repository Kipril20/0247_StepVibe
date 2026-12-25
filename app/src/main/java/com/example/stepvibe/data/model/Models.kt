package com.example.stepvibe.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null
)

data class User(
    @SerializedName("id_user") val idUser: Int = 0,
    val nama: String = "",
    val email: String = "",
    val role: String = "user",
    @SerializedName("tinggi_badan") val tinggiBadan: Double? = null,
    @SerializedName("berat_badan") val beratBadan: Double? = null,
    @SerializedName("target_langkah") val targetLangkah: Int = 10000
)

data class LoginRequest(val email: String, val password: String)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val role: String = "user",
    @SerializedName("tinggi_badan") val tinggiBadan: Double = 165.0,
    @SerializedName("berat_badan") val beratBadan: Double = 60.0
)

data class RefreshRequest(@SerializedName("refresh_token") val refreshToken: String)

data class AuthData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val user: User
)

data class StepLog(
    @SerializedName("id_log") val idLog: Int = 0,
    val tanggal: String,
    @SerializedName("jumlah_langkah") val jumlahLangkah: Int,
    @SerializedName("jarak_km") val jarakKm: Double = 0.0,
    @SerializedName("kalori_terbakar") val kaloriTerbakar: Double = 0.0,
    val catatan: String? = null
)

data class DailyReminder(
    @SerializedName("id_reminder") val idReminder: Int = 0,
    val judul: String,
    @SerializedName("waktu_pengingat") val waktuPengingat: String,
    @SerializedName("hari_aktif") val hariAktif: String = "Setiap Hari",
    @SerializedName("is_active") val isActive: Int = 1
)

data class AchievementBadge(
    @SerializedName("id_badge") val idBadge: Int = 0,
    @SerializedName("nama_badge") val namaBadge: String,
    val deskripsi: String,
    @SerializedName("syarat_langkah") val syaratLangkah: Int,
    @SerializedName("status_tercapai") val statusTercapai: Int = 0,
    @SerializedName("tanggal_diraih") val tanggalDiraih: String? = null
)