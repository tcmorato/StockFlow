package com.example.stockflow.data.remote.model

data class CadastrarProdutoResponse(
    val sucesso: Boolean,
    val mensagem: String,
    val dados: ProdutoCadastrado? = null
)

data class ProdutoCadastrado(
    val id: Int
)