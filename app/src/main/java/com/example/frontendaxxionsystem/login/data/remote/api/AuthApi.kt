package com.example.frontendaxxionsystem.login.data.remote.api

import com.example.frontendaxxionsystem.login.data.remote.dto.LoginRequest
import com.example.frontendaxxionsystem.login.data.remote.dto.LoginResponse
import com.example.frontendaxxionsystem.login.data.remote.dto.UserProfileResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("/api/usuario/perfil")
    suspend fun obtenerPerfil(): Response<UserProfileResponse>

    @POST("/api/auth/logout")
    suspend fun logout(): Response<Unit>

    @POST("/api/auth/refresh")
    fun refreshTokenSync(): retrofit2.Call<LoginResponse>
}