package com.example.account.core.network

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface AuthApi {
    @POST("/auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @POST("/auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): LoginResponse
}

interface ContactsApi {
    @GET("/contacts")
    suspend fun contacts(@Header("Authorization") bearer: String): ContactsResponse
}

// DTOs

data class LoginRequest(val username: String, val password: String)
data class RefreshRequest(val refreshToken: String)

data class LoginResponse(
    val accessToken: String,
    val refreshToken: String?,
    val expiresAt: Long?
)

data class ContactsResponse(val items: List<ContactDto>)

data class ContactDto(
    val name: String,
    val phone: String?,
    val email: String?,
    val avatarUrl: String?,
    val updatedAt: Long
)
