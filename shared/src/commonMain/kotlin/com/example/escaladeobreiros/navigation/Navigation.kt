package com.example.escaladeobreiros.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.escaladeobreiros.escala.ui.CriarEscalaScreen
import com.example.escaladeobreiros.escala.ui.GerarEscalaAutomaticaScreen
import com.example.escaladeobreiros.escala.ui.ImportarExcelScreen
import com.example.escaladeobreiros.home.viewModel.HomeViewModel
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

@Serializable
data class RotaCriarEscala(val escalaId: String? = null)

@Serializable
object RotaImportarExcel

@Serializable
object RotaGerarEscalaAutomatica

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val repository = remember { LoginRepositoryImpl() }
    val homeViewModel: HomeViewModel = viewModel()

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
                homeViewModel = homeViewModel,
                onLogout = {
                    repository.logout()
                    navController.navigate(RotaLogin) {
                        popUpTo(RotaHome) { inclusive = true }
                    }
                },
                onCriarEscalaClick = {
                    navController.navigate(RotaCriarEscala())
                },
                onEditarEscalaClick = { escalaId ->
                    navController.navigate(RotaCriarEscala(escalaId = escalaId))
                },
                onImportarExcelClick = {
                    navController.navigate(RotaImportarExcel)
                },
                onGerarEscalaAutomaticaClick = {
                    navController.navigate(RotaGerarEscalaAutomatica)
                }
            )
        }
        composable<RotaCriarEscala> { backStackEntry ->
            val savedUser = remember { repository.getCurrentUser() }
            val rota = backStackEntry.toRoute<RotaCriarEscala>()
            val homeUiState by homeViewModel.uiState.collectAsState()
            val escalaParaEditar = remember(rota.escalaId, homeUiState.escalasDoBanco) {
                rota.escalaId?.let { id ->
                    homeUiState.escalasDoBanco.find { it.escalaData.id == id }
                }
            }
            CriarEscalaScreen(
                user = savedUser,
                escalaParaEditar = escalaParaEditar,
                onVoltar = {
                    savedUser?.igrejaId?.let { id ->
                        homeViewModel.carregarEscalasDaIgreja(id, savedUser, forcarRecarga = true)
                    }
                    navController.popBackStack()
                }
            )
        }
        composable<RotaImportarExcel> {
            val savedUser = remember { repository.getCurrentUser() }
            ImportarExcelScreen(
                user = savedUser,
                onVoltar = {
                    savedUser?.igrejaId?.let { id ->
                        homeViewModel.carregarEscalasDaIgreja(id, savedUser, forcarRecarga = true)
                    }
                    navController.popBackStack()
                }
            )
        }
        composable<RotaGerarEscalaAutomatica> {
            val savedUser = remember { repository.getCurrentUser() }
            GerarEscalaAutomaticaScreen(
                user = savedUser,
                onVoltar = {
                    savedUser?.igrejaId?.let { id ->
                        homeViewModel.carregarEscalasDaIgreja(id, savedUser, forcarRecarga = true)
                    }
                    navController.popBackStack()
                }
            )
        }
    }
}
