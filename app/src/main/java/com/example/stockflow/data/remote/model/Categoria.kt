package com.example.stockflow.data.remote.model

data class Categoria(
    val id: Int,
    val nome: String,
    val descricao: String? = null
)

data class CategoriaRequest(
    val id: Int? = null,
    val nome: String,
    val descricao: String? = null
)

data class CategoriaResponse(
    val sucesso: Boolean,
    val mensagem: String,
    val dados: List<Categoria>? = null
)