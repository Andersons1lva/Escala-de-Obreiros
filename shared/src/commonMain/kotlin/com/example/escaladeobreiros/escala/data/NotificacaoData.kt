package com.example.escaladeobreiros.escala.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NotificacaoData(
    val id: String? = null,

    @SerialName("igreja_id")
    val igrejaId: String? = null,

    val titulo: String = "",
    val mensagem: String = "",
    val tipo: String = "INFO", // "CONFIRMACAO" | "IMPEDIMENTO"
    val lida: Boolean = false,

    @SerialName("created_at")
    val createdAt: String? = null
)
