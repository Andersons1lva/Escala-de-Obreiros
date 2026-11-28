package com.example.escaladeobreiros.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.escaladeobreiros.login.repository.LoginRepositoryImpl
import com.example.escaladeobreiros.login.ui.LoginRegister
import com.example.escaladeobreiros.login.ui.LoginScreen
import com.example.escaladeobreiros.ui.HomeScreen
import kotlinx.serialization.Serializable


@Serializable
object RotaLogin
@Serializable
object RotaRegister
@Serializable
object RotaHome

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val repository = remember { LoginRepositoryImpl() }

    // 1. Verifica se já existe uma sessão de usuário salva ao abrir o app
    val currentUser = remember { repository.getCurrentUser() }
    // 2. Define a tela inicial com base na sessão
    val startDestination = if (currentUser != null) RotaHome else RotaLogin

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable<RotaLogin> {
            LoginScreen(
                onIrToRegister = {
                    navController.navigate(RotaRegister)
                },
                onLoginSuccess = { user ->
                    navController.navigate(RotaHome) {
                        popUpTo(RotaLogin) { inclusive = true }
                    }
                }
            )
        }
        composable<RotaRegister> {
            LoginRegister(
                onReturnToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable<RotaHome> {
            val savedUser = remember { repository.getCurrentUser() }
            HomeScreen(
                user = savedUser,
                onLogout = {
                    repository.logout()
                    navController.navigate(RotaLogin) {
                        popUpTo(RotaHome) { inclusive = true }
                    }
                }
            )
        }
    }
}