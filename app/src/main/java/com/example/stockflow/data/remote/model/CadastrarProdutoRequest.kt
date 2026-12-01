package com.example.stockflow.data.remote.model

data class CadastrarProdutoRequest(
    val id: Int? = null,
    val nome: String,
    val descricao: String,
    val quantidade: Int,
    val preco: Double,
    val categoria_id: Int,
    val fornecedor_id: Int
)