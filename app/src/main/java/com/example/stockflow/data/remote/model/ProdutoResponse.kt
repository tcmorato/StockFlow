package com.example.stockflow.data.remote.model

data class ProdutoResponse(
    val sucesso: Boolean,
    val mensagem: String,
    val dados: List<Produto>? = null
)