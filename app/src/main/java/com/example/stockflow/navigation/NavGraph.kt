package com.example.stockflow.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.stockflow.ui.screens.login.LoginScreen
import com.example.stockflow.ui.screens.home.HomeScreen
import com.example.stockflow.ui.screens.produtos.ProdutosScreen

@Composable
fun NavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        //rota do login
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
                }
            )
        }

        //rota da home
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

        //rota da pagina de produtos
        composable("produtos") {

            ProdutosScreen(
                onVoltar = {
                    navController.popBackStack()
                }
            )
        }
    }
}