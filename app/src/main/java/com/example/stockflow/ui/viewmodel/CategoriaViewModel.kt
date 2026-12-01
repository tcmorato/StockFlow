package com.example.stockflow.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.data.remote.model.Categoria
import com.example.stockflow.data.remote.model.CategoriaRequest
import com.example.stockflow.data.repository.CategoriaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class CategoriaState(
    val carregando: Boolean = false,
    val salvando: Boolean = false,
    val operacaoSucesso: Boolean = false,
    val categorias: List<Categoria> = emptyList(),
    val mensagem: String? = null
)

class CategoriaViewModel(
    private val repository: CategoriaRepository = CategoriaRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow(CategoriaState())
    val estado: StateFlow<CategoriaState> = _estado.asStateFlow()

    fun carregarCategorias() {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                carregando = true,
                mensagem = null
            )

            try {
                val resposta = repository.listarCategorias()

                if (resposta.sucesso && resposta.dados != null) {
                    _estado.value = _estado.value.copy(
                        carregando = false,
                        categorias = resposta.dados,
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

    fun salvarCategoria(
        id: Int? = null,
        nome: String,
        descricao: String?
    ) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                salvando = true,
                operacaoSucesso = false,
                mensagem = null
            )

            try {
                val request = CategoriaRequest(
                    id = id,
                    nome = nome.trim(),
                    descricao = descricao?.trim()?.takeIf { it.isNotEmpty() }
                )

                val resposta = if (id == null) {
                    repository.cadastrarCategoria(request)
                } else {
                    repository.atualizarCategoria(request)
                }

                if (resposta.sucesso) {
                    val listaAtualizada = repository.listarCategorias()
                    _estado.value = _estado.value.copy(
                        salvando = false,
                        operacaoSucesso = true,
                        mensagem = resposta.mensagem,
                        categorias = listaAtualizada.dados ?: _estado.value.categorias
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

    fun excluirCategoria(id: Int) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                carregando = true,
                mensagem = null
            )

            try {
                val resposta = repository.excluirCategoria(id)

                if (resposta.sucesso) {
                    val listaAtualizada = repository.listarCategorias()
                    _estado.value = _estado.value.copy(
                        carregando = false,
                        mensagem = resposta.mensagem,
                        categorias = listaAtualizada.dados ?: _estado.value.categorias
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