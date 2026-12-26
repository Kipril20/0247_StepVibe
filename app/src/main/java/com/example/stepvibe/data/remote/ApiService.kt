package com.example.stepvibe.data.remote

import com.example.stepvibe.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<User>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/refresh")
    suspend fun refreshToken(@Body request: RefreshRequest): Response<ApiResponse<AuthData>>

    @GET("profile")
    suspend fun getProfile(): Response<ApiResponse<User>>

    @PUT("profile")
    suspend fun updateProfile(@Body user: User): Response<ApiResponse<Any>>

    @GET("step-logs")
    suspend fun getStepLogs(
        @Query("q") query: String? = null,
        @Query("tanggal") tanggal: String? = null
    ): Response<ApiResponse<List<StepLog>>>

    @POST("step-logs")
    suspend fun createStepLog(@Body log: StepLog): Response<ApiResponse<StepLog>>

    @PUT("step-logs/{id}")
    suspend fun updateStepLog(@Path("id") id: Int, @Body log: StepLog): Response<ApiResponse<Any>>

    @DELETE("step-logs/{id}")
    suspend fun deleteStepLog(@Path("id") id: Int): Response<ApiResponse<Any>>
