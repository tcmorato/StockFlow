package com.example.stockflow.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

data class Modulo(
    val nome: String,
    val descricao: String,
    val icone: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    nomeUsuario: String,
    usuarioId: Int,
    onOpenProdutos: () -> Unit,
    onLogout: () -> Unit
) {

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    val modulos = listOf(
        Modulo(
            nome = "Produtos",
            descricao = "Gerenciar produtos do estoque",
            icone = Icons.Default.Inventory2
        ),
        Modulo(
            nome = "Categorias",
            descricao = "Organizar produtos por categorias",
            icone = Icons.Default.Category
        ),
        Modulo(
            nome = "Fornecedores",
            descricao = "Gerenciar fornecedores",
            icone = Icons.Default.LocalShipping
        ),
        Modulo(
            nome = "Movimentações",
            descricao = "Registrar entradas e saídas",
            icone = Icons.Default.SwapHoriz
        ),
        Modulo(
            nome = "Configurações",
            descricao = "Personalizar o aplicativo",
            icone = Icons.Default.Settings
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("StockFlow")
                }
            )
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            //mensagem de boas vindas
            item {

                Column {

                    Text(
                        text = "Olá, $nomeUsuario!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Bem-vindo ao sistema de controle de estoque."
                    )
                }
            }

            item {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.primaryContainer
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = "Sessão iniciada",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text("Usuário: $nomeUsuario")

                        Text("ID: $usuarioId")
                    }
                }
            }

            item {

                Text(
                    text = "Módulos do sistema",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
//pega os módulos do sistema
            items(modulos) { modulo ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = modulo.icone,
                            contentDescription = modulo.nome,
                            tint = MaterialTheme.colorScheme.primary
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp)
                        ) {

                            Text(
                                text = modulo.nome,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = modulo.descricao,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Button(
                            onClick = {

                                if (modulo.nome == "Produtos") {

                                    onOpenProdutos()

                                } else {

                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            "${modulo.nome}: módulo em desenvolvimento."
                                        )
                                    }
                                }
                            }
                        ) {

                            Text("Abrir")
                        }
                    }
                }
            }

            item {

                Button(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Icon(
                        imageVector = Icons.Default.Logout,
                        contentDescription = "Sair"
                    )

                    Spacer(modifier = Modifier.padding(start = 8.dp))

                    Text("Sair")
                }
            }
        }
    }
}