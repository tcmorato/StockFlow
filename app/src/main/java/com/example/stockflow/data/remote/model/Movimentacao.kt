package com.example.stockflow.data.remote.model

data class Movimentacao(
    val id: Int,
    val produto_id: Int,
    val produto: String,
    val usuario_id: Int,
    val usuario: String,
    val tipo: String,
    val quantidade: Int,
    val data: String
)

data class MovimentacaoResponse(
    val sucesso: Boolean,
    val mensagem: String,
    val dados: List<Movimentacao>? = null
)

data class RegistrarMovimentacaoRequest(
    val produto_id: Int,
    val usuario_id: Int,
    val tipo: String,
    val quantidade: Int
)