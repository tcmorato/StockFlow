package com.example.stockflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.data.remote.model.Fornecedor
import com.example.stockflow.data.remote.model.FornecedorRequest
import com.example.stockflow.data.repository.FornecedorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class FornecedorState(
    val carregando: Boolean = false,
    val salvando: Boolean = false,
    val operacaoSucesso: Boolean = false,
    val fornecedores: List<Fornecedor> = emptyList(),
    val mensagem: String? = null
)

class FornecedorViewModel(
    private val repository: FornecedorRepository = FornecedorRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(FornecedorState())
    val estado: StateFlow<FornecedorState> = _estado.asStateFlow()

    fun carregarFornecedores() {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                carregando = true,
                mensagem = null
            )

            try {
                val resposta = repository.listarFornecedores()

                if (resposta.sucesso && resposta.dados != null) {
                    _estado.value = _estado.value.copy(
                        carregando = false,
                        fornecedores = resposta.dados,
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

    fun salvarFornecedor(
        id: Int? = null,
        nome: String,
        telefone: String?,
        email: String?
    ) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                salvando = true,
                operacaoSucesso = false,
                mensagem = null
            )

            try {
                val request = FornecedorRequest(
                    id = id,
                    nome = nome.trim(),
                    telefone = telefone?.trim()?.takeIf { it.isNotEmpty() },
                    email = email?.trim()?.takeIf { it.isNotEmpty() }
                )

                val resposta = if (id == null) {
                    repository.cadastrarFornecedor(request)
                } else {
                    repository.atualizarFornecedor(request)
                }

                if (resposta.sucesso) {
                    val listaAtualizada = repository.listarFornecedores()
                    _estado.value = _estado.value.copy(
                        salvando = false,
                        operacaoSucesso = true,
                        mensagem = resposta.mensagem,
                        fornecedores = listaAtualizada.dados ?: _estado.value.fornecedores
                    )
                } else {
                    _estado.value = _estado.value.copy(
                        salvando = false,
                        operacaoSucesso = false,
                        mensagem = resposta.mensagem
                    )
                }
            } catch (e: IOException) {
                _estado.value = _estado.value.copy(
                    salvando = false,
                    operacaoSucesso = false,
                    mensagem = "Não foi possível conectar ao servidor."
                )
            } catch (e: HttpException) {
                _estado.value = _estado.value.copy(
                    salvando = false,
                    operacaoSucesso = false,
                    mensagem = "Erro HTTP: ${e.code()}"
                )
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(
                    salvando = false,
                    operacaoSucesso = false,
                    mensagem = "Erro inesperado: ${e.localizedMessage}"
                )
            }
        }
    }

    fun excluirFornecedor(id: Int) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                carregando = true,
                mensagem = null
            )

            try {
                val resposta = repository.excluirFornecedor(id)

                if (resposta.sucesso) {
                    val listaAtualizada = repository.listarFornecedores()
                    _estado.value = _estado.value.copy(
                        carregando = false,
                        mensagem = resposta.mensagem,
                        fornecedores = listaAtualizada.dados ?: _estado.value.fornecedores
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
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(
                    carregando = false,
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