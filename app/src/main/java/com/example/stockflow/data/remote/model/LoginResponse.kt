package com.example.stockflow.data.remote.model

data class LoginResponse(
    val sucesso: Boolean,
    val mensagem: String,
    val dados: Usuario? = null
)

data class Usuario(
    val id: Int,
    val nome: String,
    val usuario: String
)