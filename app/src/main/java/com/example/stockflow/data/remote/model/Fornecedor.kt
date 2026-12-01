package com.example.stockflow.data.remote.model

data class Fornecedor(
    val id: Int,
    val nome: String,
    val telefone: String? = null,
    val email: String? = null
)

data class FornecedorRequest(
    val id: Int? = null,
    val nome: String,
    val telefone: String? = null,
    val email: String? = null
)

data class FornecedorResponse(
    val sucesso: Boolean,
    val mensagem: String,
    val dados: List<Fornecedor>? = null
)

data class OperacaoResponse(
    val sucesso: Boolean,
    val mensagem: String
)