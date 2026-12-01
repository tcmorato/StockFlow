package com.example.stockflow.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.stockflow.data.local.ConfiguracoesDataStore
import com.example.stockflow.data.local.PreferenciasUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ConfiguracoesViewModel(application: Application) : AndroidViewModel(application) {

    private val dataStore = ConfiguracoesDataStore(application.applicationContext)

    val preferencias: StateFlow<PreferenciasUsuario> = dataStore.preferenciasFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PreferenciasUsuario()
        )

    private val _mensagem = MutableStateFlow<String?>(null)
    val mensagem: StateFlow<String?> = _mensagem.asStateFlow()

    fun alterarModoEscuro(ativado: Boolean) {
        viewModelScope.launch {
            dataStore.salvarModoEscuro(ativado)
        }
    }

    fun alterarEstoqueMinimo(quantidade: Int) {
        viewModelScope.launch {
            dataStore.salvarEstoqueMinimo(quantidade)
            _mensagem.value = "Limite de alerta atualizado para $quantidade un."
        }
    }

    fun limparMensagem() {
        _mensagem.value = null
    }
}