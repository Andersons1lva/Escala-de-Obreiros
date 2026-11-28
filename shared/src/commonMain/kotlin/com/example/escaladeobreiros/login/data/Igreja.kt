package com.example.escaladeobreiros.login.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class Igreja(
    val id: String? = null,
    @SerialName("nome")
    val name: String = "",

    @SerialName("codigo_licenca")
    val codigoLicenca: String = "",

    @SerialName("codigo_convite_obreiro")
    val codigoConviteObreiro: String = "",

    @SerialName("status_assinatura")
    val statusAssinatura: String = "ATIVA",

    @SerialName("data_vencimento")
    val dataVencimento: String? = null
)
