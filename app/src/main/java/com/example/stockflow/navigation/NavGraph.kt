package com.example.stockflow.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.stockflow.ui.screens.cadastro.CadastroScreen
import com.example.stockflow.ui.screens.categorias.CategoriasScreen
import com.example.stockflow.ui.screens.configuracoes.ConfiguracoesScreen
import com.example.stockflow.ui.screens.fornecedores.FornecedoresScreen
import com.example.stockflow.ui.screens.home.HomeScreen
import com.example.stockflow.ui.screens.login.LoginScreen
import com.example.stockflow.ui.screens.movimentacoes.MovimentacoesScreen
import com.example.stockflow.ui.screens.produtos.ProdutosScreen

@Composable
fun NavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        composable("login") {

            LoginScreen(
                onLoginSuccess = { id, nome ->

                    navController.navigate(
                        "home/$id/${Uri.encode(nome)}"
                    ) {
                        popUpTo("login") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },
                onIrParaCadastro = {
                    navController.navigate("cadastro")
                }
            )
        }

        composable("cadastro") {

            CadastroScreen(
                onCadastroConcluido = {
                    navController.popBackStack()
                },
                onVoltarLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "home/{usuarioId}/{nomeUsuario}",
            arguments = listOf(
                navArgument("usuarioId") {
                    type = NavType.IntType
                },
                navArgument("nomeUsuario") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->

            val usuarioId =
                backStackEntry.arguments?.getInt("usuarioId") ?: 0

            val nomeUsuario =
                backStackEntry.arguments?.getString("nomeUsuario") ?: ""

            HomeScreen(
                nomeUsuario = nomeUsuario,
                usuarioId = usuarioId,

                onOpenProdutos = {
                    navController.navigate("produtos")
                },

                onOpenCategorias = {
                    navController.navigate("categorias")
                },

                onOpenFornecedores = {
                    navController.navigate("fornecedores")
                },

                onOpenMovimentacoes = {
                    navController.navigate("movimentacoes/$usuarioId")
                },

                onOpenConfiguracoes = {
                    navController.navigate("configuracoes")
                },

                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home/{usuarioId}/{nomeUsuario}") {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }

        composable("produtos") {

            ProdutosScreen(
                onVoltar = {
                    navController.popBackStack()
                }
            )
        }

        composable("categorias") {

            CategoriasScreen(
                onVoltar = {
                    navController.popBackStack()
                }
            )
        }

        composable("fornecedores") {

            FornecedoresScreen(
                onVoltar = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "movimentacoes/{usuarioId}",
            arguments = listOf(
                navArgument("usuarioId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val usuarioId =
                backStackEntry.arguments?.getInt("usuarioId") ?: 0

            MovimentacoesScreen(
                usuarioId = usuarioId,
                onVoltar = {
                    navController.popBackStack()
                }
            )
        }

        composable("configuracoes") {

            ConfiguracoesScreen(
                onVoltar = {
                    navController.popBackStack()
                }
            )
        }
    }
}