package com.example.escaladeobreiros.login.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String? = null,
    @SerialName("nome")
    val name: String = "",
    val email:String ="",
    val password: String="",
    val role: String = "OBREIRO",
    val sexo: String? = null, // "M" ou "F"

    @SerialName("igreja_id")
    val igrejaId: String? = null
)