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

actual fun agendarLembreteNativoDoCelular(
    context: Any?,
    id: Int,
    horarioMillis: Long,
    titulo: String,
    mensagem: String
) {
    // Desktop Alarm implementation
}
