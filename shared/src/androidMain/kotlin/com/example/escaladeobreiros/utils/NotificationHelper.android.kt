package com.example.escaladeobreiros.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

private const val CANAL_ID = "gesob_lembrete_canal"
private const val CANAL_NOME = "Lembretes de Escala GESOB"

@Composable
actual fun rememberNotificationPermissionLauncher(): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    return remember {
        {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
actual fun rememberDispararNotificacaoNativa(): (titulo: String, mensagem: String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { titulo, mensagem ->
            dispararNotificacaoAndroid(context, titulo, mensagem)
        }
    }
}

private fun dispararNotificacaoAndroid(
    context: Context,
    titulo: String,
    mensagem: String
) {
    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        ?: return

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            CANAL_ID,
            CANAL_NOME,
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Lembretes diários e notificações de escala da igreja"
            enableVibration(true)
        }
        notificationManager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(context, CANAL_ID)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(titulo)
        .setContentText(mensagem)
        .setStyle(NotificationCompat.BigTextStyle().bigText(mensagem))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
}
