package com.example.escaladeobreiros.escala.repository

import com.example.escaladeobreiros.escala.data.EscalaComItensData
import com.example.escaladeobreiros.escala.data.EscalaData
import com.example.escaladeobreiros.escala.data.ItemEscalaData
import com.example.escaladeobreiros.escala.data.NotificacaoData
import com.example.escaladeobreiros.login.data.User
import com.example.escaladeobreiros.network.SupaBaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class EscalaRepositoryImpl : EscalaRepository {

    private val client = SupaBaseClient.client

    override suspend fun criarEscala(
        escala: EscalaData,
        itens: List<ItemEscalaData>
    ): Result<Unit> {
        return try {
            val escalaCriada = client.from("escalas")
                .insert(escala) { select() }
                .decodeSingle<EscalaData>()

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

    override suspend fun atualizarEscala(
        escala: EscalaData,
        novosItens: List<ItemEscalaData>
    ): Result<Unit> {
        return try {
            val escalaId = escala.id?.takeIf { it.isNotBlank() }
                ?: return Result.failure(IllegalArgumentException("ID da escala inválido para atualização."))

            client.from("escalas")
                .update(escala) {
                    filter {
                        eq("id", escalaId)
                    }
                }

            client.from("itens_escala")
                .delete {
                    filter {
                        eq("escala_id", escalaId)
                    }
                }

            val itensComEscalaId = novosItens.map { item ->
                item.copy(id = null, escalaId = escalaId)
            }

            if (itensComEscalaId.isNotEmpty()) {
                client.from("itens_escala").insert(itensComEscalaId)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deletarEscala(escalaId: String): Result<Unit> {
        return try {
            client.from("itens_escala")
                .delete {
                    filter {
                        eq("escala_id", escalaId)
                    }
                }

            client.from("escalas")
                .delete {
                    filter {
                        eq("id", escalaId)
                    }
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

    override suspend fun buscarEscalasComItensDaIgreja(igrejaId: String): Result<List<EscalaComItensData>> {
        return try {
            val escalas = client.from("escalas")
                .select(Columns.raw("*, itens_escala(*)")) {
                    filter {
                        eq("igreja_id", igrejaId)
                    }
                }.decodeList<EscalaComItensData>()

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

    override suspend fun enviarNotificacao(notificacao: NotificacaoData): Result<Unit> {
        return try {
            client.from("notificacoes").insert(notificacao)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun buscarNotificacoes(igrejaId: String): Result<List<NotificacaoData>> {
        return try {
            val lista = client.from("notificacoes")
                .select {
                    filter {
                        eq("igreja_id", igrejaId)
                    }
                }.decodeList<NotificacaoData>()

            Result.success(lista)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun marcarComoLida(notificacaoId: String): Result<Unit> {
        return try {
            client.from("notificacoes")
                .update(
                    {
                        set("lida", true)
                    }
                ) {
                    filter {
                        eq("id", notificacaoId)
                    }
                }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun marcarTodasComoLidas(igrejaId: String): Result<Unit> {
        return try {
            client.from("notificacoes")
                .update(
                    {
                        set("lida", true)
                    }
                ) {
                    filter {
                        eq("igreja_id", igrejaId)
                    }
                }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deletarNotificacao(notificacaoId: String): Result<Unit> {
        return try {
            client.from("notificacoes")
                .delete {
                    filter {
                        eq("id", notificacaoId)
                    }
                }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
