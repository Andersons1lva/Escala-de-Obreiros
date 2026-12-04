package com.example.escaladeobreiros.escala.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EscalaData(
    val id: String? = null,
    val data: String = "", // "YYYY-MM-DD"
    val horario: String = "19:00",
    val titulo: String = "",
    val local: String = "Templo Principal",

    @SerialName("igreja_id")
    val igrejaId: String? = null
)

@Serializable
data class ItemEscalaData(
    val id: String? = null,

    @SerialName("escala_id")
    val escalaId: String? = null,

    @SerialName("nome_funcao")
    val nomeFuncao: String = "",

    @SerialName("usuario_id")
    val usuarioId: String? = null,

    @SerialName("status_presenca")
    val statusPresenca: String = "PENDENTE"
)

@Serializable
data class EscalaComItensData(
    val id: String? = null,
    val data: String = "",
    val horario: String = "19:00",
    val titulo: String = "",
    val local: String = "Templo Principal",

    @SerialName("igreja_id")
    val igrejaId: String? = null,

    @SerialName("itens_escala")
    val itensEscala: List<ItemEscalaData> = emptyList()
)
