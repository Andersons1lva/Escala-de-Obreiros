package com.example.escaladeobreiros.utils

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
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
import com.example.escaladeobreiros.home.viewModel.EscalaCompletaUi
import com.example.escaladeobreiros.login.data.User
import com.example.escaladeobreiros.shared.R
import java.util.Calendar
import java.util.Date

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

@Composable
actual fun rememberAgendarLembretesAutomaticos(
    user: User?,
    escalasDoBanco: List<EscalaCompletaUi>
) {
    val context = LocalContext.current
    LaunchedEffect(user?.id, escalasDoBanco) {
        if (user != null && user.role != "GESTOR" && escalasDoBanco.isNotEmpty()) {
            agendarLembretesDaEscala(context, user, escalasDoBanco)
        }
    }
}

fun dispararNotificacaoAndroid(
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

    val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }

    val pendingIntent = if (intent != null) {
        PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    } else null

    val notification = NotificationCompat.Builder(context, CANAL_ID)
        .setSmallIcon(R.drawable.emblema_dourado_sem_nome_24x24)
        .setColor(0xFF0F1E36.toInt())
        .setContentTitle(titulo)
        .setContentText(mensagem)
        .setStyle(NotificationCompat.BigTextStyle().bigText(mensagem))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(pendingIntent)
        .setAutoCancel(true)
        .build()

    notificationManager.notify((System.currentTimeMillis() % 10000).toInt(), notification)
}

actual fun agendarLembreteNativoDoCelular(
    context: Any?,
    id: Int,
    horarioMillis: Long,
    titulo: String,
    mensagem: String
) {
    val androidContext = context as? Context ?: return
    val alarmManager = androidContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

    val intent = Intent(androidContext, LembreteEscalaReceiver::class.java).apply {
        putExtra("TITULO", titulo)
        putExtra("MENSAGEM", mensagem)
    }

    val pendingIntent = PendingIntent.getBroadcast(
        androidContext,
        id,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    if (horarioMillis > System.currentTimeMillis()) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, horarioMillis, pendingIntent)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, horarioMillis, pendingIntent)
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, horarioMillis, pendingIntent)
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, horarioMillis, pendingIntent)
            }
            println("⏰ ALARME GESOB AGENDADO COM SUCESSO PARA: ${Date(horarioMillis)} (id=$id)")
        } catch (e: Exception) {
            e.printStackTrace()
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, horarioMillis, pendingIntent)
        }
    }
}

private fun agendarLembretesDaEscala(
    context: Context,
    user: User,
    escalasDoBanco: List<EscalaCompletaUi>
) {
    escalasDoBanco.forEach { escalaUi ->
        val escala = escalaUi.escalaData
        val itemObreiro = escalaUi.itensComObreiros.firstOrNull { it.first.usuarioId == user.id || it.second?.id == user.id }?.first

        if (itemObreiro != null && itemObreiro.statusPresenca != "IMPEDIDO") {
            try {
                val dataPartes = escala.data.split("-")
                val horaPartes = escala.horario.split(":")

                if (dataPartes.size == 3 && horaPartes.size >= 2) {
                    val ano = dataPartes[0].toInt()
                    val mes = dataPartes[1].toInt() - 1
                    val dia = dataPartes[2].toInt()
                    val hora = horaPartes[0].toInt()
                    val minuto = horaPartes[1].toInt()

                    // 🎯 USA HOUR_OF_DAY PARA FORMATO RÍGIDO DE 24 HORAS
                    val cal = Calendar.getInstance().apply {
                        clear()
                        set(Calendar.YEAR, ano)
                        set(Calendar.MONTH, mes)
                        set(Calendar.DAY_OF_MONTH, dia)
                        set(Calendar.HOUR_OF_DAY, hora)
                        set(Calendar.MINUTE, minuto)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val cultoMillis = cal.timeInMillis

                    // 1º Lembrete: 2 Horas Antes do Culto
                    val duasHorasAntesMillis = cultoMillis - (2 * 60 * 60 * 1000)
                    if (duasHorasAntesMillis > System.currentTimeMillis()) {
                        val idAlarme = ((escala.id ?: "${escala.data}_${escala.horario}").hashCode() + 100)
                        agendarLembreteNativoDoCelular(
                            context = context,
                            id = idAlarme,
                            horarioMillis = duasHorasAntesMillis,
                            titulo = "Lembrete de Escala GESOB",
                            mensagem = "Olá ${user.name}! Faltam 2 horas para o ${escala.titulo} às ${escala.horario} (Função: ${itemObreiro.nomeFuncao})."
                        )
                    }

                    // 2º Lembrete: De Manhã às 08:00 AM do Dia do Culto
                    val calManha = Calendar.getInstance().apply {
                        clear()
                        set(Calendar.YEAR, ano)
                        set(Calendar.MONTH, mes)
                        set(Calendar.DAY_OF_MONTH, dia)
                        set(Calendar.HOUR_OF_DAY, 8)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    val manhaMillis = calManha.timeInMillis
                    if (manhaMillis > System.currentTimeMillis()) {
                        val idAlarmeManha = ((escala.id ?: "${escala.data}_${escala.horario}").hashCode() + 200)
                        agendarLembreteNativoDoCelular(
                            context = context,
                            id = idAlarmeManha,
                            horarioMillis = manhaMillis,
                            titulo = "Lembrete de Escala GESOB",
                            mensagem = "Olá ${user.name}! Hoje você está escalado(a) para o ${escala.titulo} às ${escala.horario} (Função: ${itemObreiro.nomeFuncao})."
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}
