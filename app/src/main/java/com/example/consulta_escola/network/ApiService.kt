package com.example.consulta_escola.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("/api/connect") // Endpoint no seu backend
    suspend fun connect(@Body request: AuthRequest): Response<AuthResponse>
}
    