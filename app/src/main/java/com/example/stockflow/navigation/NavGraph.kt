package com.example.stockflow.navigation

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.stockflow.ui.screens.login.LoginScreen
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text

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

            val usuarioId = backStackEntry.arguments
                ?.getInt("usuarioId") ?: 0

            val nomeUsuario = backStackEntry.arguments
                ?.getString("nomeUsuario") ?: ""

            HomeScreenTemporaria(
                usuarioId = usuarioId,
                nomeUsuario = nomeUsuario
            )
        }
    }
}

@Composable
fun HomeScreenTemporaria(
    usuarioId: Int,
    nomeUsuario: String
) {

    Column(
        modifier = androidx.compose.ui.Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        androidx.compose.material3.Text(
            text = "Bem-vindo ao StockFlow!",
            style = MaterialTheme.typography.headlineMedium
        )

        androidx.compose.foundation.layout.Spacer(
            modifier = androidx.compose.ui.Modifier.height(16.dp)
        )

        androidx.compose.material3.Text(
            text = "Olá, $nomeUsuario!"
        )

        androidx.compose.foundation.layout.Spacer(
            modifier = androidx.compose.ui.Modifier.height(8.dp)
        )

        androidx.compose.material3.Text(
            text = "ID do usuário: $usuarioId"
        )
    }
}