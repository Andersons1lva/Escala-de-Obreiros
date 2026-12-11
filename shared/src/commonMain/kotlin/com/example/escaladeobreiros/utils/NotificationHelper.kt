package com.example.escaladeobreiros.utils

import androidx.compose.runtime.Composable

@Composable
expect fun rememberNotificationPermissionLauncher(): () -> Unit

@Composable
expect fun rememberDispararNotificacaoNativa(): (titulo: String, mensagem: String) -> Unit
