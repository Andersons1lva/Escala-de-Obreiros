package com.example.escaladeobreiros.escala.domain

import com.example.escaladeobreiros.escala.data.EscalaComItensData
import com.example.escaladeobreiros.login.data.User
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.random.Random

enum class RestricaoGenero {
    QUALQUER,
    MASCULINO,
    FEMININO
}

data class DiaCultoConfig(
    val diaDaSemana: DayOfWeek,
    val titulo: String,
    val horario: String = "19:00",
    val local: String = "Templo Principal",
    val ativo: Boolean = true,
    val restricaoGenero: RestricaoGenero = RestricaoGenero.QUALQUER
)

data class FuncaoConfig(
    val id: Int,
    val nomeFuncao: String,
    val quantidade: Int = 1,
    val restricaoGenero: RestricaoGenero = RestricaoGenero.QUALQUER
)

data class ConfiguracaoGeracaoEscala(
    val dataInicioIso: String,
    val dataFimIso: String,
    val diasCulto: List<DiaCultoConfig>,
    val funcoes: List<FuncaoConfig>,
    val obreirosSelecionados: List<User>,
    val incluirGestor: Boolean = false,
    val escalasExistentes: List<EscalaComItensData> = emptyList(),
    val seed: Long? = null
)

data class ItemEscalaGerado(
    val nomeFuncao: String,
    val obreiro: User? = null
)

data class EscalaGeradaPrevia(
    val dataIso: String,
    val horario: String,
    val titulo: String,
    val local: String,
    val itens: List<ItemEscalaGerado>,
    val possuiConflitoDataHorario: Boolean = false
)

object GeradorEscalaAutomatica {

    fun gerar(config: ConfiguracaoGeracaoEscala): List<EscalaGeradaPrevia> {
        val inicio = parseIsoDate(config.dataInicioIso) ?: return emptyList()
        val fim = parseIsoDate(config.dataFimIso) ?: return emptyList()
        if (fim < inicio) return emptyList()

        val diasAtivosPorDiaSemana = config.diasCulto
            .filter { it.ativo }
            .associateBy { it.diaDaSemana }

        if (diasAtivosPorDiaSemana.isEmpty()) return emptyList()

        val funcoesValidas = config.funcoes
            .filter { it.nomeFuncao.isNotBlank() && it.quantidade > 0 }
        if (funcoesValidas.isEmpty()) return emptyList()

        val poolFiltrado = config.obreirosSelecionados
            .filter { user ->
                user.id != null && (config.incluirGestor || !user.role.equals("GESTOR", ignoreCase = true))
            }

        val random = if (config.seed != null) Random(config.seed) else Random.Default

        // Embaralha o pool inicial para evitar viés alfabético nos empates
        val ordemBase = poolFiltrado.shuffled(random)
        val indiceBase = ordemBase.mapIndexedNotNull { idx, user ->
            user.id?.let { it to idx }
        }.toMap()

        // Contagem de escalações e última data servida considerando histórico existente
        val contagem = mutableMapOf<String, Int>()
        val ultimaData = mutableMapOf<String, String>()
        val chavesExistentes = mutableSetOf<String>()

        poolFiltrado.forEach { user ->
            user.id?.let { contagem[it] = 0 }
        }

        config.escalasExistentes.forEach { escala ->
            val chave = "${escala.data.trim()}|${escala.horario.trim()}"
            chavesExistentes.add(chave)

            escala.itensEscala.forEach { item ->
                val obreiroId = item.usuarioId ?: return@forEach
                contagem[obreiroId] = (contagem[obreiroId] ?: 0) + 1
                val anterior = ultimaData[obreiroId]
                if (anterior == null || escala.data > anterior) {
                    ultimaData[obreiroId] = escala.data
                }
            }
        }

        val resultado = mutableListOf<EscalaGeradaPrevia>()
        var dataAtual = inicio

        while (dataAtual <= fim) {
            val diaConfig = diasAtivosPorDiaSemana[dataAtual.dayOfWeek]
            if (diaConfig != null) {
                val dataIso = dataAtual.toString()
                val conflito = chavesExistentes.contains("${dataIso}|${diaConfig.horario.trim()}")
                val alocadosNesteCulto = mutableSetOf<String>()
                val itens = mutableListOf<ItemEscalaGerado>()

                funcoesValidas.forEach { funcao ->
                    val restricaoEfetiva = if (funcao.restricaoGenero != RestricaoGenero.QUALQUER) {
                        funcao.restricaoGenero
                    } else {
                        diaConfig.restricaoGenero
                    }

                    repeat(funcao.quantidade) {
                        val candidatosNaoRepetidos = poolFiltrado.filter { user ->
                            user.id !in alocadosNesteCulto && atendeRestricaoGenero(user, restricaoEfetiva)
                        }
                        val escolhido = escolherProximoObreiro(
                            candidatos = candidatosNaoRepetidos,
                            contagem = contagem,
                            ultimaData = ultimaData,
                            indiceBase = indiceBase
                        )

                        if (escolhido?.id != null) {
                            val id = escolhido.id
                            alocadosNesteCulto.add(id)
                            contagem[id] = (contagem[id] ?: 0) + 1
                            ultimaData[id] = dataIso
                        }

                        itens.add(
                            ItemEscalaGerado(
                                nomeFuncao = funcao.nomeFuncao.trim(),
                                obreiro = escolhido
                            )
                        )
                    }
                }

                resultado.add(
                    EscalaGeradaPrevia(
                        dataIso = dataIso,
                        horario = diaConfig.horario.trim().ifBlank { "19:00" },
                        titulo = diaConfig.titulo.trim().ifBlank { "Culto" },
                        local = diaConfig.local.trim().ifBlank { "Templo Principal" },
                        itens = itens,
                        possuiConflitoDataHorario = conflito
                    )
                )
            }

            dataAtual = dataAtual.plus(1, DateTimeUnit.DAY)
        }

        return resultado
    }

    private fun escolherProximoObreiro(
        candidatos: List<User>,
        contagem: Map<String, Int>,
        ultimaData: Map<String, String>,
        indiceBase: Map<String, Int>
    ): User? {
        if (candidatos.isEmpty()) return null
        return candidatos.minWithOrNull(
            compareBy<User>(
                { contagem[it.id] ?: 0 },
                { ultimaData[it.id] ?: "" },
                { indiceBase[it.id] ?: Int.MAX_VALUE }
            )
        )
    }

    private fun atendeRestricaoGenero(user: User, restricao: RestricaoGenero): Boolean {
        return when (restricao) {
            RestricaoGenero.QUALQUER -> true
            RestricaoGenero.MASCULINO -> user.sexo.equals("M", ignoreCase = true)
            RestricaoGenero.FEMININO -> user.sexo.equals("F", ignoreCase = true)
        }
    }

    private fun parseIsoDate(iso: String): LocalDate? {
        return try {
            LocalDate.parse(iso.trim())
        } catch (_: Exception) {
            null
        }
    }
}
