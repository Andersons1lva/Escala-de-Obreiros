package com.example.escaladeobreiros.login.repository

import com.example.escaladeobreiros.login.data.Igreja
import com.example.escaladeobreiros.login.data.SessionManager
import com.example.escaladeobreiros.login.data.User
import com.example.escaladeobreiros.network.SupaBaseClient
import io.github.jan.supabase.postgrest.from

class LoginRepositoryImpl(
    private val sessionManager: SessionManager = SessionManager()
) : LoginRepository {

    private val client = SupaBaseClient.client

    // 1. Cadastro do Obreiro
    override suspend fun registerObreiro(
        name: String,
        email: String,
        password: String,
        codigoConvite: String,
        sexo: String
    ): Result<Unit> {
        return try {
            // Busca a igreja que tem o código de convite digitado
            val igreja = client.from("igrejas")
                .select {
                    filter {
                        eq("codigo_convite_obreiro", codigoConvite.trim())
                    }
                }.decodeSingleOrNull<Igreja>()
                ?: return Result.failure(Exception("Código da igreja inválido ou não encontrado."))

            // Cria o usuário com role OBREIRO vinculado ao ID da igreja encontrada
            val newUser = User(
                name = name,
                email = email,
                password = password,
                role = "OBREIRO",
                sexo = sexo,
                igrejaId = igreja.id
            )

            client.from("usuarios").insert(newUser)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // 2. Cadastro do Gestor + Igreja
    override suspend fun registerGestor(
        nomeIgreja: String,
        name: String,
        email: String,
        password: String,
        codigoLicenca: String,
        sexo: String
    ): Result<Unit> {
        return try {
            // Gera um código de convite único para os futuros obreiros dessa igreja
            val codigoConviteGerado = "CONVITE-${(1000..9999).random()}"

            // Cria a nova igreja no banco
            val novaIgreja = Igreja(
                name = nomeIgreja,
                codigoLicenca = codigoLicenca.trim(),
                codigoConviteObreiro = codigoConviteGerado,
                statusAssinatura = "ATIVA"
            )

            // Insere a igreja e obtém o registro criado com o ID gerado pelo Postgres
            val igrejaCriada = client.from("igrejas")
                .insert(novaIgreja) { select() }
                .decodeSingle<Igreja>()

            // Cria o usuário GESTOR vinculado ao ID da nova igreja
            val newGestor = User(
                name = name,
                email = email,
                password = password,
                role = "GESTOR",
                sexo = sexo,
                igrejaId = igrejaCriada.id
            )

            client.from("usuarios").insert(newGestor)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getCurrentUser(): User? {
        return sessionManager.getSavedUser()
    }

    override suspend fun loginUser(email: String, password: String): Result<User> {
        return try {
            val user = client.from("usuarios")
                .select {
                    filter {
                        eq("email", email)
                        eq("password", password)
                    }
                }.decodeSingleOrNull<User>()
                ?: return Result.failure(Exception("E-mail ou senha incorretos."))

            // 💾 Grava o usuário na sessão local
            sessionManager.saveUserSession(user)

            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun buscarIgreja(igrejaId: String): Result<Igreja> {
        return try {
            val igreja = client.from("igrejas")
                .select {
                    filter {
                        eq("id", igrejaId)
                    }
                }.decodeSingle<Igreja>()

            Result.success(igreja)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun logout() {
        sessionManager.clearSession()
    }
}