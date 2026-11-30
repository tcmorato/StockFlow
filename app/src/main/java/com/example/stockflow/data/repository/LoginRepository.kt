package com.example.stockflow.data.repository

import com.example.stockflow.data.remote.RetrofitClient
import com.example.stockflow.data.remote.ApiService
import com.example.stockflow.data.remote.model.LoginRequest
import com.example.stockflow.data.remote.model.LoginResponse

class LoginRepository(
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun login(
        usuario: String,
        senha: String
    ): LoginResponse {

        val request = LoginRequest(
            usuario = usuario,
            senha = senha
        )

        return api.login(request)
    }
}