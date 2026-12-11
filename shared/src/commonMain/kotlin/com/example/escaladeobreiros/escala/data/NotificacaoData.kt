package com.example.escaladeobreiros.escala.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NotificacaoData(
    val id: String? = null,

    @SerialName("igreja_id")
    val igrejaId: String? = null,

    @SerialName("usuario_id_destino")
    val usuarioIdDestino: String? = null,

    @SerialName("role_destino")
    val roleDestino: String? = "GESTOR",

    val titulo: String = "",
    val mensagem: String = "",
    val tipo: String = "INFO",
    val lida: Boolean = false,

    @SerialName("created_at")
    val createdAt: String? = null
)
