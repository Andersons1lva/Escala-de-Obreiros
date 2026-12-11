package com.example.escaladeobreiros.escala.repository

import com.example.escaladeobreiros.escala.data.EscalaComItensData
import com.example.escaladeobreiros.escala.data.EscalaData
import com.example.escaladeobreiros.escala.data.ItemEscalaData
import com.example.escaladeobreiros.escala.data.NotificacaoData
import com.example.escaladeobreiros.login.data.User

interface EscalaRepository {
    suspend fun criarEscala(
        escala: EscalaData,
        itens: List<ItemEscalaData>
    ): Result<Unit>

    suspend fun atualizarEscala(
        escala: EscalaData,
        novosItens: List<ItemEscalaData>
    ): Result<Unit>

    suspend fun deletarEscala(escalaId: String): Result<Unit>
    suspend fun buscarObreirosDaIgreja(igrejaId: String): Result<List<User>>
    suspend fun buscarEscalasDaIgreja(igrejaId: String): Result<List<EscalaData>>
    suspend fun buscarEscalasComItensDaIgreja(igrejaId: String): Result<List<EscalaComItensData>>
    suspend fun buscarItensDaEscala(escalaId: String): Result<List<ItemEscalaData>>
    suspend fun atualizarPresenca(itemEscalaId: String, status: String): Result<Unit>

    suspend fun enviarNotificacao(notificacao: NotificacaoData): Result<Unit>
    suspend fun buscarNotificacoes(igrejaId: String): Result<List<NotificacaoData>>
    suspend fun marcarComoLida(notificacaoId: String): Result<Unit>
    suspend fun marcarTodasComoLidas(igrejaId: String): Result<Unit>
    suspend fun deletarNotificacao(notificacaoId: String): Result<Unit>
}
