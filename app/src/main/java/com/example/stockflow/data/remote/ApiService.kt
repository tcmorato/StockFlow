package com.example.stockflow.data.remote

import com.example.stockflow.data.remote.model.LoginRequest
import com.example.stockflow.data.remote.model.LoginResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {

    @POST("login.php")
    suspend fun login(
        @Body dados: LoginRequest
    ): LoginResponse

}