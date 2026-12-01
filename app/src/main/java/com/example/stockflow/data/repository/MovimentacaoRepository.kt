package com.example.stockflow.data.repository

import com.example.stockflow.data.remote.ApiService
import com.example.stockflow.data.remote.RetrofitClient
import com.example.stockflow.data.remote.model.MovimentacaoResponse
import com.example.stockflow.data.remote.model.OperacaoResponse
import com.example.stockflow.data.remote.model.RegistrarMovimentacaoRequest
import com.google.gson.Gson
import retrofit2.Response

class MovimentacaoRepository(
    private val api: ApiService = RetrofitClient.api
) {

    suspend fun listarMovimentacoes(): MovimentacaoResponse {
        return api.listarMovimentacoes()
    }

    suspend fun registrarMovimentacao(
        dados: RegistrarMovimentacaoRequest
    ): OperacaoResponse {
        return extrairResposta(api.registrarMovimentacao(dados))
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