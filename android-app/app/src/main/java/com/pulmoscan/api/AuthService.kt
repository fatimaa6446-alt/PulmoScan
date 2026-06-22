package com.pulmoscan.api

import com.pulmoscan.data.models.LoginRequest
import com.pulmoscan.data.models.LoginResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthService {
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/register")
    suspend fun register(@Body request: LoginRequest): Response<LoginResponse>
}
