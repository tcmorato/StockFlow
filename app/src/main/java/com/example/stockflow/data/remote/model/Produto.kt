package com.example.stockflow.data.remote.model

data class Produto(
    val id: Int,
    val nome: String,
    val descricao: String?,
    val quantidade: Int,
    val preco: Double,
    val categoria: String,
    val fornecedor: String
)