package com.example.stockflow.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "stockflow_prefs")

data class PreferenciasUsuario(
    val modoEscuro: Boolean = false,
    val estoqueMinimoAlerta: Int = 5
)

class ConfiguracoesDataStore(private val context: Context) {

    companion object {
        private val KEY_MODO_ESCURO = booleanPreferencesKey("modo_escuro")
        private val KEY_ESTOQUE_MINIMO = intPreferencesKey("estoque_minimo_alerta")
    }

    val preferenciasFlow: Flow<PreferenciasUsuario> = context.dataStore.data.map { prefs ->
        PreferenciasUsuario(
            modoEscuro = prefs[KEY_MODO_ESCURO] ?: false,
            estoqueMinimoAlerta = prefs[KEY_ESTOQUE_MINIMO] ?: 5
        )
    }

    suspend fun salvarModoEscuro(ativado: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_MODO_ESCURO] = ativado
        }
    }

    suspend fun salvarEstoqueMinimo(quantidade: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ESTOQUE_MINIMO] = quantidade
        }
    }
}