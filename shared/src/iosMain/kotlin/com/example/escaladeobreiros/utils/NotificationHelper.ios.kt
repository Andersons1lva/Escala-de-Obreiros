package com.example.escaladeobreiros.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberNotificationPermissionLauncher(): () -> Unit {
    return remember { {} }
}

@Composable
actual fun rememberDispararNotificacaoNativa(): (titulo: String, mensagem: String) -> Unit {
    return remember { { _, _ -> } }
}
