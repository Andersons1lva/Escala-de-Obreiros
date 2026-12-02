package com.example.escaladeobreiros.escala.repository

import com.example.escaladeobreiros.escala.data.EscalaData
import com.example.escaladeobreiros.escala.data.ItemEscalaData
import com.example.escaladeobreiros.login.data.User
import com.example.escaladeobreiros.network.SupaBaseClient
import io.github.jan.supabase.postgrest.from

class EscalaRepositoryImpl : EscalaRepository {

    private val client = SupaBaseClient.client

    override suspend fun criarEscala(
        escala: EscalaData,
        itens: List<ItemEscalaData>
    ): Result<Unit> {
        return try {
            // 1. Insere a escala e retorna a escala criada com o ID do Postgres
            val escalaCriada = client.from("escalas")
                .insert(escala) { select() }
                .decodeSingle<EscalaData>()

            // 2. Preenche o escalaId nos itens e insere na tabela itens_escala
            val itensComEscalaId = itens.map { item ->
                item.copy(escalaId = escalaCriada.id)
            }

            if (itensComEscalaId.isNotEmpty()) {
                client.from("itens_escala").insert(itensComEscalaId)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun buscarObreirosDaIgreja(igrejaId: String): Result<List<User>> {
        return try {
            val obreiros = client.from("usuarios")
                .select {
                    filter {
                        eq("igreja_id", igrejaId)
                    }
                }.decodeList<User>()

            Result.success(obreiros)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun buscarEscalasDaIgreja(igrejaId: String): Result<List<EscalaData>> {
        return try {
            val escalas = client.from("escalas")
                .select {
                    filter {
                        eq("igreja_id", igrejaId)
                    }
                }.decodeList<EscalaData>()

            Result.success(escalas)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun buscarItensDaEscala(escalaId: String): Result<List<ItemEscalaData>> {
        return try {
            val itens = client.from("itens_escala")
                .select {
                    filter {
                        eq("escala_id", escalaId)
                    }
                }.decodeList<ItemEscalaData>()

            Result.success(itens)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun atualizarPresenca(itemEscalaId: String, status: String): Result<Unit> {
        return try {
            client.from("itens_escala")
                .update(
                    {
                        set("status_presenca", status)
                    }
                ) {
                    filter {
                        eq("id", itemEscalaId)
                    }
                }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
