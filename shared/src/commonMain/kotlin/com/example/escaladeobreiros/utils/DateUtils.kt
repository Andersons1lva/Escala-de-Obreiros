package com.example.escaladeobreiros.utils

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun formatarDataParaExibicao(dataIso: String): String {
    if (dataIso.isBlank()) return ""
    try {
        val dataTratada = dataIso.trim()
        if (dataTratada.contains("-")) {
            val partes = dataTratada.split("-")
            if (partes.size == 3) {
                return "${partes[2]}/${partes[1]}/${partes[0]}"
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return dataIso.trim()
}

fun converterDataBrParaIso(dataBr: String): String {
    if (dataBr.isBlank()) return ""
    try {
        val dataTratada = dataBr.trim()
        if (dataTratada.contains("/")) {
            val partes = dataTratada.split("/")
            if (partes.size == 3) {
                val dia = partes[0].padStart(2, '0')
                val mes = partes[1].padStart(2, '0')
                val ano = partes[2]
                return "$ano-$mes-$dia"
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return dataBr.trim()
}

fun obterDataHojeIso(): String {
    val timeZone = TimeZone.currentSystemDefault()
    return kotlin.time.Clock.System.now().toLocalDateTime(timeZone).date.toString()
}

fun obterDataHojeFormatadaBr(): String {
    return formatarDataParaExibicao(obterDataHojeIso())
}
