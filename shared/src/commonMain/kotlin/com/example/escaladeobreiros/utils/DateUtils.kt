package com.example.escaladeobreiros.utils

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun formatarDataParaExibicao(dataIso: String): String {
    if (dataIso.isBlank()) return ""
    try {
        val partes = dataIso.trim().split("-")
        if (partes.size == 3) {
            return "${partes[2]}/${partes[1]}/${partes[0]}"
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return dataIso
}

fun obterDataHojeIso(): String {
    val timeZone = TimeZone.currentSystemDefault()
    return kotlin.time.Clock.System.now().toLocalDateTime(timeZone).date.toString()
}

fun obterDataHojeFormatadaBr(): String {
    return formatarDataParaExibicao(obterDataHojeIso())
}
