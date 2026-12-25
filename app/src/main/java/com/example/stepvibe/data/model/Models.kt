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

