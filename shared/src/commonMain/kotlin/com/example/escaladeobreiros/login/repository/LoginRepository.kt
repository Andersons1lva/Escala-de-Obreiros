package com.example.escaladeobreiros.login.repository

import com.example.escaladeobreiros.login.data.User

interface LoginRepository {

    suspend fun registerObreiro(
        name: String,
        email: String,
        password: String,
        codigoConvite: String,
        sexo: String
    ): Result<Unit>


    suspend fun registerGestor(
        nomeIgreja: String,
        name: String,
        email: String,
        password: String,
        codigoLicenca: String,
        sexo: String
    ): Result<Unit>

    suspend fun loginUser(email: String, password: String): Result<User>
    suspend fun buscarIgreja(igrejaId: String): Result<com.example.escaladeobreiros.login.data.Igreja>
}