package com.example.stockflow.ui.viewmodel

data class LoginState(
    val carregando: Boolean = false,
    val sucesso: Boolean = false,
    val mensagem: String? = null,
    val usuarioId: Int? = null,
    val nomeUsuario: String? = null
)