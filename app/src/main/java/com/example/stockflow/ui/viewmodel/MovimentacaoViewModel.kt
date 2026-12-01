package com.example.stockflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.data.remote.model.Movimentacao
import com.example.stockflow.data.remote.model.RegistrarMovimentacaoRequest
import com.example.stockflow.data.repository.MovimentacaoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class MovimentacaoState(
    val carregando: Boolean = false,
    val registrando: Boolean = false,
    val operacaoSucesso: Boolean = false,
    val movimentacoes: List<Movimentacao> = emptyList(),
    val mensagem: String? = null
)

class MovimentacaoViewModel(
    private val repository: MovimentacaoRepository = MovimentacaoRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(MovimentacaoState())
    val estado: StateFlow<MovimentacaoState> = _estado.asStateFlow()

    fun carregarMovimentacoes() {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                carregando = true,
                mensagem = null
            )

            try {
                val resposta = repository.listarMovimentacoes()

                if (resposta.sucesso && resposta.dados != null) {
                    _estado.value = _estado.value.copy(
                        carregando = false,
                        movimentacoes = resposta.dados,
                        mensagem = null
                    )
                } else {
                    _estado.value = _estado.value.copy(
                        carregando = false,
                        mensagem = resposta.mensagem
                    )
                }
            } catch (e: IOException) {
                _estado.value = _estado.value.copy(
                    carregando = false,
                    mensagem = "Não foi possível conectar ao servidor."
                )
            } catch (e: HttpException) {
                _estado.value = _estado.value.copy(
                    carregando = false,
                    mensagem = "Erro HTTP: ${e.code()}"
                )
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(
                    carregando = false,
                    mensagem = "Erro inesperado: ${e.localizedMessage}"
                )
            }
        }
    }

    fun registrarMovimentacao(
        produtoId: Int,
        usuarioId: Int,
        tipo: String,
        quantidade: Int
    ) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                registrando = true,
                operacaoSucesso = false,
                mensagem = null
            )

            try {
                val request = RegistrarMovimentacaoRequest(
                    produto_id = produtoId,
                    usuario_id = usuarioId,
                    tipo = tipo,
                    quantidade = quantidade
                )

                val resposta = repository.registrarMovimentacao(request)

                if (resposta.sucesso) {
                    val listaAtualizada = repository.listarMovimentacoes()
                    _estado.value = _estado.value.copy(
                        registrando = false,
                        operacaoSucesso = true,
                        mensagem = resposta.mensagem,
                        movimentacoes = listaAtualizada.dados ?: _estado.value.movimentacoes
                    )
                } else {
                    _estado.value = _estado.value.copy(
                        registrando = false,
                        operacaoSucesso = false,
                        mensagem = resposta.mensagem
                    )
                }
            } catch (e: IOException) {
                _estado.value = _estado.value.copy(
                    registrando = false,
                    operacaoSucesso = false,
                    mensagem = "Não foi possível conectar ao servidor."
                )
            } catch (e: HttpException) {
                _estado.value = _estado.value.copy(
                    registrando = false,
                    operacaoSucesso = false,
                    mensagem = "Erro HTTP: ${e.code()}"
                )
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(
                    registrando = false,
                    operacaoSucesso = false,
                    mensagem = "Erro inesperado: ${e.localizedMessage}"
                )
            }
        }
    }

    fun limparMensagem() {
        _estado.value = _estado.value.copy(mensagem = null)
    }

    fun resetarOperacaoSucesso() {
        _estado.value = _estado.value.copy(
            operacaoSucesso = false,
            mensagem = null
        )
    }
}