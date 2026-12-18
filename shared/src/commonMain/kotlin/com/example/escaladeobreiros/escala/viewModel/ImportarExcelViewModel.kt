package com.example.escaladeobreiros.escala.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.escaladeobreiros.escala.data.EscalaData
import com.example.escaladeobreiros.escala.data.ItemEscalaData
import com.example.escaladeobreiros.escala.data.NotificacaoData
import com.example.escaladeobreiros.escala.repository.EscalaRepository
import com.example.escaladeobreiros.escala.repository.EscalaRepositoryImpl
import com.example.escaladeobreiros.login.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FuncaoParsed(
    val nomeFuncao: String,
    val nomesObreiros: String
)

data class EscalaParsed(
    val data: String, // "YYYY-MM-DD"
    val horario: String = "19:00",
    val titulo: String,
    val funcoes: List<FuncaoParsed> = emptyList()
)

data class ImportarExcelUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val escalasPrevia: List<EscalaParsed> = emptyList(),
    val errorMessage: String? = null
)

class ImportarExcelViewModel(
    private val repository: EscalaRepository = EscalaRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImportarExcelUiState())
    val uiState: StateFlow<ImportarExcelUiState> = _uiState.asStateFlow()

    // Faz o parse do texto CSV/Planilha colado ou carregado
    fun parsearPlanilha(conteudoTexto: String) {
        if (conteudoTexto.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Insira ou cole o conteúdo da planilha.") }
            return
        }

        try {
            val textoFormatado = decodificarEntidadesXml(conteudoTexto)
            val linhas = textoFormatado.trim().split("\n").map { it.trim() }.filter { it.isNotBlank() }
            if (linhas.isEmpty()) return

            val cabecalho = linhas[0].split(",", ";", "\t").map { it.trim().uppercase() }
            val indexDia = cabecalho.indexOfFirst { it.contains("DIA") }
            val indexProg = cabecalho.indexOfFirst { it.contains("PROG") || it.contains("CULTO") }

            val colunasFuncoes = cabecalho.mapIndexedNotNull { index, col ->
                if (index != indexDia && index != indexProg && col.isNotBlank()) {
                    Pair(index, col)
                } else null
            }

            val escalasAnalisadas = mutableListOf<EscalaParsed>()

            for (i in 1 until linhas.size) {
                val valores = linhas[i].split(",", ";", "\t").map { it.trim() }
                val diaStr = if (indexDia >= 0 && indexDia < valores.size) valores[indexDia] else "2026-11-${i}"
                val progStr = if (indexProg >= 0 && indexProg < valores.size) valores[indexProg] else "Culto de Louvor"

                val funcoes = colunasFuncoes.mapNotNull { (idx, nomeCol) ->
                    val nomes = if (idx < valores.size) valores[idx] else ""
                    if (nomes.isNotBlank() && nomes != "X") {
                        FuncaoParsed(nomeFuncao = nomeCol, nomesObreiros = nomes)
                    } else null
                }

                escalasAnalisadas.add(
                    EscalaParsed(
                        data = diaStr,
                        titulo = progStr,
                        funcoes = funcoes
                    )
                )
            }

            _uiState.update {
                it.copy(
                    escalasPrevia = escalasAnalisadas,
                    errorMessage = null
                )
            }
        } catch (e: Exception) {
            _uiState.update { it.copy(errorMessage = "Erro ao ler formato da planilha: ${e.message}") }
        }
    }

    // Publica todas as escalas analisadas no Supabase de uma só vez
    fun publicarEscalas(igrejaId: String) {
        val previas = _uiState.value.escalasPrevia
        if (previas.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                // Busca os obreiros da igreja para associar os nomes
                val obreirosResult = repository.buscarObreirosDaIgreja(igrejaId)
                val obreiros = obreirosResult.getOrDefault(emptyList())

                previas.forEach { previa ->
                    val dataFormatadaIso = formatarParaDataIso(previa.data)

                    val novaEscala = EscalaData(
                        data = dataFormatadaIso,
                        horario = previa.horario,
                        titulo = previa.titulo,
                        local = "Templo Principal",
                        igrejaId = igrejaId
                    )

                    val itensData = mutableListOf<ItemEscalaData>()

                    previa.funcoes.forEach { funcao ->
                        // Tenta encontrar os obreiros por nome
                        val nomesDivididos = funcao.nomesObreiros.split("E", ",", "ET").map { it.trim().lowercase() }
                        val obreirosEncontrados = obreiros.filter { ob ->
                            nomesDivididos.any { n -> ob.name.lowercase().contains(n) || n.contains(ob.name.lowercase()) }
                        }

                        if (obreirosEncontrados.isNotEmpty()) {
                            obreirosEncontrados.forEach { ob ->
                                itensData.add(
                                    ItemEscalaData(
                                        nomeFuncao = funcao.nomeFuncao,
                                        usuarioId = ob.id,
                                        statusPresenca = "PENDENTE"
                                    )
                                )
                            }
                        } else {
                            itensData.add(
                                ItemEscalaData(
                                    nomeFuncao = funcao.nomeFuncao,
                                    usuarioId = null,
                                    statusPresenca = "PENDENTE"
                                )
                            )
                        }
                    }

                    // ⚠️ EXIGE SUCESSO DO SUPABASE: Se o Postgres recusar, o getOrThrow() lança a exceção!
                    val result = repository.criarEscala(novaEscala, itensData)
                    result.getOrThrow()

                    // 🔔 Notifica individualmente cada Obreiro escalado na planilha
                    itensData.forEach { item ->
                        item.usuarioId?.let { obreiroId ->
                            val notificacao = NotificacaoData(
                                igrejaId = igrejaId,
                                usuarioIdDestino = obreiroId,
                                roleDestino = "OBREIRO",
                                titulo = "Você foi Escalado(a)! 📋",
                                mensagem = "Você foi escalado(a) para o ${previa.titulo} no dia $dataFormatadaIso às ${previa.horario} na função ${item.nomeFuncao}.",
                                tipo = "NOVA_ESCALA"
                            )
                            repository.enviarNotificacao(notificacao)
                        }
                    }
                }

                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false, 
                        errorMessage = e.message ?: "Erro ao publicar no Supabase."
                    ) 
                }
            }
        }
    }

    private fun formatarParaDataIso(diaStr: String): String {
        val limpo = diaStr.trim().uppercase()

        if (limpo.matches(Regex("""\d{4}-\d{2}-\d{2}"""))) {
            return limpo
        }

        if (limpo.matches(Regex("""\d{2}/\d{2}/\d{4}"""))) {
            val partes = limpo.split("/")
            return "${partes[2]}-${partes[1]}-${partes[0]}"
        }

        val matchDiaMes = Regex("""\d{2}/\d{2}""").find(limpo)?.value
        if (matchDiaMes != null) {
            val partes = matchDiaMes.split("/")
            return "2026-${partes[1]}-${partes[0]}"
        }

        return "2026-11-01"
    }

    private fun decodificarEntidadesXml(texto: String): String {
        if (!texto.contains("&#")) return texto

        val regexDecimal = Regex("""&#(\d+);?""")
        var resultado = regexDecimal.replace(texto) { match ->
            val code = match.groupValues[1].toIntOrNull()
            if (code != null) {
                code.toChar().toString()
            } else {
                match.value
            }
        }

        resultado = resultado
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&amp;", "&")

        return resultado
    }
}
