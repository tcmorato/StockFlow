package com.example.stockflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.data.remote.model.CadastrarProdutoRequest
import com.example.stockflow.data.repository.ProdutoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ProdutoViewModel(
    private val repository: ProdutoRepository = ProdutoRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(ProdutoState())
    val estado: StateFlow<ProdutoState> = _estado.asStateFlow()

    fun carregarProdutos() {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                carregando = true,
                mensagem = null
            )

            try {
                val resposta = repository.listarProdutos()

                if (resposta.sucesso && resposta.dados != null) {
                    _estado.value = _estado.value.copy(
                        carregando = false,
                        produtos = resposta.dados,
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

    fun salvarProduto(
        id: Int? = null,
        nome: String,
        descricao: String,
        quantidade: Int,
        preco: Double,
        categoriaId: Int,
        fornecedorId: Int
    ) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                salvando = true,
                operacaoSucesso = false,
                mensagem = null
            )

            try {
                val request = CadastrarProdutoRequest(
                    id = id,
                    nome = nome.trim(),
                    descricao = descricao.trim(),
                    quantidade = quantidade,
                    preco = preco,
                    categoria_id = categoriaId,
                    fornecedor_id = fornecedorId
                )

                val resposta = if (id == null) {
                    repository.cadastrarProduto(request)
                } else {
                    repository.atualizarProduto(request)
                }

                if (resposta.sucesso) {
                    val listaAtualizada = repository.listarProdutos()
                    _estado.value = _estado.value.copy(
                        salvando = false,
                        operacaoSucesso = true,
                        mensagem = resposta.mensagem,
                        produtos = listaAtualizada.dados ?: _estado.value.produtos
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

    fun excluirProduto(id: Int) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                carregando = true,
                mensagem = null
            )

            try {
                val resposta = repository.excluirProduto(id)

                if (resposta.sucesso) {
                    val listaAtualizada = repository.listarProdutos()
                    _estado.value = _estado.value.copy(
                        carregando = false,
                        mensagem = resposta.mensagem,
                        produtos = listaAtualizada.dados ?: _estado.value.produtos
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