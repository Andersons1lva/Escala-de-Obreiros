package com.example.escaladeobreiros.utils

import androidx.compose.runtime.Composable
import com.example.escaladeobreiros.home.viewModel.EscalaCompletaUi
import com.example.escaladeobreiros.login.data.User

@Composable
expect fun rememberNotificationPermissionLauncher(): () -> Unit

@Composable
expect fun rememberDispararNotificacaoNativa(): (titulo: String, mensagem: String) -> Unit

@Composable
expect fun rememberAgendarLembretesAutomaticos(
    user: User?,
    escalasDoBanco: List<EscalaCompletaUi>
)

expect fun agendarLembreteNativoDoCelular(
    context: Any?,
    id: Int,
    horarioMillis: Long,
    titulo: String,
    mensagem: String
)
