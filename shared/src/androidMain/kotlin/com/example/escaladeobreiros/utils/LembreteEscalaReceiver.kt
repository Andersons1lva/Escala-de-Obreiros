package com.example.escaladeobreiros.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class LembreteEscalaReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val titulo = intent.getStringExtra("TITULO") ?: "Lembrete de Escala GESOB"
        val mensagem = intent.getStringExtra("MENSAGEM") ?: "Você tem um culto agendado para hoje!"

        dispararNotificacaoAndroid(context, titulo, mensagem)
    }
}
