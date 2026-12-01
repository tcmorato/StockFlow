package com.example.stockflow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stockflow.navigation.NavGraph
import com.example.stockflow.ui.theme.StockFlowTheme
import com.example.stockflow.ui.viewmodel.ConfiguracoesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val configuracoesViewModel: ConfiguracoesViewModel = viewModel()
            val prefs by configuracoesViewModel.preferencias.collectAsStateWithLifecycle()

            StockFlowTheme(darkTheme = prefs.modoEscuro) {
                NavGraph()
            }
        }
    }
}