package com.example.stockflow.data.remote.model

data class CadastrarUsuarioRequest(
    val nome: String,
    val usuario: String,
    val senha: String
)