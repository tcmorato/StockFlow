package com.example.stockflow.data.repository

import com.example.stockflow.data.remote.ApiService
import com.example.stockflow.data.remote.RetrofitClient
import com.example.stockflow.data.remote.model.CadastrarProdutoRequest
import com.example.stockflow.data.remote.model.CadastrarProdutoResponse
import com.example.stockflow.data.remote.model.ProdutoResponse

class ProdutoRepository(
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun listarProdutos(): ProdutoResponse {
        return api.listarProdutos()
    }

    suspend fun cadastrarProduto(
        produto: CadastrarProdutoRequest
    ): CadastrarProdutoResponse {

        return api.cadastrarProduto(produto)
    }
}