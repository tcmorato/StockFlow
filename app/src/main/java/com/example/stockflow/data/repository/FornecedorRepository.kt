package com.example.stockflow.data.repository

import com.example.stockflow.data.remote.ApiService
import com.example.stockflow.data.remote.RetrofitClient
import com.example.stockflow.data.remote.model.FornecedorRequest
import com.example.stockflow.data.remote.model.FornecedorResponse
import com.example.stockflow.data.remote.model.OperacaoResponse
import com.google.gson.Gson
import retrofit2.Response

class FornecedorRepository(
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun listarFornecedores(): FornecedorResponse {
        return api.listarFornecedores()
    }

    suspend fun cadastrarFornecedor(dados: FornecedorRequest): OperacaoResponse {
        return extrairResposta(api.cadastrarFornecedor(dados))
    }

    suspend fun atualizarFornecedor(dados: FornecedorRequest): OperacaoResponse {
        return extrairResposta(api.atualizarFornecedor(dados))
    }

    suspend fun excluirFornecedor(id: Int): OperacaoResponse {
        return extrairResposta(api.excluirFornecedor(id))
    }

    private fun extrairResposta(response: Response<OperacaoResponse>): OperacaoResponse {
        if (response.isSuccessful && response.body() != null) {
            return response.body()!!
        }

        val erroJson = response.errorBody()?.string()
        if (!erroJson.isNullOrBlank()) {
            try {
                return Gson().fromJson(erroJson, OperacaoResponse::class.java)
            } catch (_: Exception) {
            }
        }

        return OperacaoResponse(
            sucesso = false,
            mensagem = "Erro na operação (Código HTTP ${response.code()})"
        )
    }
}