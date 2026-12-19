package com.example.escaladeobreiros.escala.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.escaladeobreiros.escala.data.EscalaComItensData
import com.example.escaladeobreiros.escala.data.EscalaData
import com.example.escaladeobreiros.escala.data.ItemEscalaData
import com.example.escaladeobreiros.escala.data.NotificacaoData
import com.example.escaladeobreiros.escala.domain.ConfiguracaoGeracaoEscala
import com.example.escaladeobreiros.escala.domain.DiaCultoConfig
import com.example.escaladeobreiros.escala.domain.EscalaGeradaPrevia
import com.example.escaladeobreiros.escala.domain.FuncaoConfig
import com.example.escaladeobreiros.escala.domain.GeradorEscalaAutomatica
import com.example.escaladeobreiros.escala.domain.RestricaoGenero
import com.example.escaladeobreiros.escala.repository.EscalaRepository
import com.example.escaladeobreiros.escala.repository.EscalaRepositoryImpl
import com.example.escaladeobreiros.login.data.User
import com.example.escaladeobreiros.utils.converterDataBrParaIso
import com.example.escaladeobreiros.utils.formatarDataParaExibicao
import com.example.escaladeobreiros.utils.obterDataHojeIso
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

enum class EtapaGeracaoAutomatica {
    CONFIGURACAO,
    PREVIA
}

data class GerarEscalaAutomaticaUiState(
    val etapaAtual: EtapaGeracaoAutomatica = EtapaGeracaoAutomatica.CONFIGURACAO,
    val isCarregandoDados: Boolean = false,
    val isPublicando: Boolean = false,
    val isSuccess: Boolean = false,
    val dataInicioBr: String = "",
    val dataFimBr: String = "",
    val diasCulto: List<DiaCultoConfig> = diasCultoPadrao(),
    val funcoes: List<FuncaoConfig> = listOf(
        FuncaoConfig(id = 1, nomeFuncao = "Recolher Oferta", quantidade = 2),
        FuncaoConfig(id = 2, nomeFuncao = "Água do Pastor", quantidade = 1)
    ),
    val obreirosDaIgreja: List<User> = emptyList(),
    val obreirosSelecionadosIds: Set<String> = emptySet(),
    val incluirGestor: Boolean = false,
    val escalasExistentes: List<EscalaComItensData> = emptyList(),
    val escalasPrevia: List<EscalaGeradaPrevia> = emptyList(),
    val resumoDistribuicao: Map<String, Int> = emptyMap(),
    val seedAtual: Long = 1L,
    val errorMessage: String? = null
)

private fun diasCultoPadrao(): List<DiaCultoConfig> = listOf(
    DiaCultoConfig(DayOfWeek.SUNDAY, "Culto de Louvor e Adoração", "19:00", "Templo Principal", ativo = true),
    DiaCultoConfig(DayOfWeek.MONDAY, "Culto de Segunda", "19:30", "Templo Principal", ativo = false),
    DiaCultoConfig(DayOfWeek.TUESDAY, "Culto de Ensino e Doutrina", "19:30", "Templo Principal", ativo = true),
    DiaCultoConfig(DayOfWeek.WEDNESDAY, "Culto de Quarta", "19:30", "Templo Principal", ativo = false),
    DiaCultoConfig(DayOfWeek.THURSDAY, "Círculo de Oração", "19:30", "Templo Principal", ativo = true),
    DiaCultoConfig(DayOfWeek.FRIDAY, "Culto de Sexta", "19:30", "Templo Principal", ativo = false),
    DiaCultoConfig(DayOfWeek.SATURDAY, "Culto de Jovens", "19:00", "Templo Principal", ativo = false)
)

class GerarEscalaAutomaticaViewModel(
    private val repository: EscalaRepository = EscalaRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(estadoInicial())
    val uiState: StateFlow<GerarEscalaAutomaticaUiState> = _uiState.asStateFlow()

    private var proximoFuncaoId = 3

    private fun estadoInicial(): GerarEscalaAutomaticaUiState {
        val hoje = try {
            LocalDate.parse(obterDataHojeIso())
        } catch (_: Exception) {
            LocalDate(2026, 1, 1)
        }
        val fim = hoje.plus(30, DateTimeUnit.DAY)
        return GerarEscalaAutomaticaUiState(
            dataInicioBr = formatarDataParaExibicao(hoje.toString()),
            dataFimBr = formatarDataParaExibicao(fim.toString())
        )
    }

    fun carregarDados(igrejaId: String) {
        if (igrejaId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCarregandoDados = true, errorMessage = null) }
            try {
                coroutineScope {
                    val defObreiros = async { repository.buscarObreirosDaIgreja(igrejaId) }
                    val defEscalas = async { repository.buscarEscalasComItensDaIgreja(igrejaId) }

                    val obreiros = defObreiros.await().getOrDefault(emptyList())
                    val escalas = defEscalas.await().getOrDefault(emptyList())

                    // Por padrão, apenas OBREIRO entra selecionado
                    val idsPadrao = obreiros
                        .filter { !it.role.equals("GESTOR", ignoreCase = true) }
                        .mapNotNull { it.id }
                        .toSet()

                    _uiState.update {
                        it.copy(
                            isCarregandoDados = false,
                            obreirosDaIgreja = obreiros,
                            obreirosSelecionadosIds = idsPadrao,
                            escalasExistentes = escalas
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isCarregandoDados = false,
                        errorMessage = e.message ?: "Erro ao carregar dados da igreja."
                    )
                }
            }
        }
    }

    fun atualizarDataInicio(valor: String) {
        _uiState.update { it.copy(dataInicioBr = valor, errorMessage = null) }
    }

    fun atualizarDataFim(valor: String) {
        _uiState.update { it.copy(dataFimBr = valor, errorMessage = null) }
    }

    fun alternarDiaCulto(dia: DayOfWeek) {
        _uiState.update { state ->
            state.copy(
                diasCulto = state.diasCulto.map {
                    if (it.diaDaSemana == dia) it.copy(ativo = !it.ativo) else it
                }
            )
        }
    }

    fun atualizarDiaCulto(
        dia: DayOfWeek,
        titulo: String,
        horario: String,
        local: String,
        restricaoGenero: RestricaoGenero
    ) {
        _uiState.update { state ->
            state.copy(
                diasCulto = state.diasCulto.map {
                    if (it.diaDaSemana == dia) {
                        it.copy(
                            titulo = titulo,
                            horario = horario,
                            local = local,
                            restricaoGenero = restricaoGenero
                        )
                    } else it
                }
            )
        }
    }

    fun adicionarFuncao() {
        val novoId = proximoFuncaoId++
        _uiState.update { state ->
            state.copy(funcoes = state.funcoes + FuncaoConfig(id = novoId, nomeFuncao = "", quantidade = 1))
        }
    }

    fun removerFuncao(id: Int) {
        _uiState.update { state ->
            state.copy(funcoes = state.funcoes.filterNot { it.id == id })
        }
    }

    fun atualizarFuncao(
        id: Int,
        nome: String,
        quantidade: Int,
        restricaoGenero: RestricaoGenero
    ) {
        val qtdValida = quantidade.coerceIn(1, 20)
        _uiState.update { state ->
            state.copy(
                funcoes = state.funcoes.map {
                    if (it.id == id) {
                        it.copy(
                            nomeFuncao = nome,
                            quantidade = qtdValida,
                            restricaoGenero = restricaoGenero
                        )
                    } else it
                }
            )
        }
    }

    fun alternarIncluirGestor(incluir: Boolean) {
        _uiState.update { state ->
            val novosIds = if (incluir) {
                state.obreirosSelecionadosIds + state.obreirosDaIgreja
                    .filter { it.role.equals("GESTOR", ignoreCase = true) }
                    .mapNotNull { it.id }
            } else {
                state.obreirosSelecionadosIds - state.obreirosDaIgreja
                    .filter { it.role.equals("GESTOR", ignoreCase = true) }
                    .mapNotNull { it.id }
                    .toSet()
            }
            state.copy(incluirGestor = incluir, obreirosSelecionadosIds = novosIds)
        }
    }

    fun alternarObreiroSelecionado(userId: String) {
        _uiState.update { state ->
            val atual = state.obreirosSelecionadosIds
            val novo = if (userId in atual) atual - userId else atual + userId
            state.copy(obreirosSelecionadosIds = novo)
        }
    }

    fun marcarTodosObreiros(marcar: Boolean) {
        _uiState.update { state ->
            val elegiveis = state.obreirosDaIgreja
                .filter { state.incluirGestor || !it.role.equals("GESTOR", ignoreCase = true) }
                .mapNotNull { it.id }
                .toSet()
            state.copy(obreirosSelecionadosIds = if (marcar) elegiveis else emptySet())
        }
    }

    fun gerarPrevia() {
        val state = _uiState.value
        val dataInicioIso = converterDataBrParaIso(state.dataInicioBr)
        val dataFimIso = converterDataBrParaIso(state.dataFimBr)

        if (state.diasCulto.none { it.ativo }) {
            _uiState.update { it.copy(errorMessage = "Selecione pelo menos um dia de culto.") }
            return
        }
        if (state.funcoes.none { it.nomeFuncao.isNotBlank() }) {
            _uiState.update { it.copy(errorMessage = "Adicione pelo menos uma função com nome.") }
            return
        }

        val obreirosSelecionados = state.obreirosDaIgreja.filter { it.id in state.obreirosSelecionadosIds }
        if (obreirosSelecionados.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Selecione pelo menos um obreiro para o sorteio.") }
            return
        }

        val config = ConfiguracaoGeracaoEscala(
            dataInicioIso = dataInicioIso,
            dataFimIso = dataFimIso,
            diasCulto = state.diasCulto,
            funcoes = state.funcoes,
            obreirosSelecionados = obreirosSelecionados,
            incluirGestor = state.incluirGestor,
            escalasExistentes = state.escalasExistentes,
            seed = state.seedAtual
        )

        val previas = GeradorEscalaAutomatica.gerar(config)
        if (previas.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Nenhuma data encontrada para os dias selecionados nesse período.")
            }
            return
        }

        _uiState.update {
            it.copy(
                etapaAtual = EtapaGeracaoAutomatica.PREVIA,
                escalasPrevia = previas,
                resumoDistribuicao = calcularResumo(previas),
                errorMessage = null
            )
        }
    }

    fun sortearNovamente() {
        _uiState.update { it.copy(seedAtual = it.seedAtual + 1L) }
        gerarPrevia()
    }

    fun voltarParaConfiguracao() {
        _uiState.update { it.copy(etapaAtual = EtapaGeracaoAutomatica.CONFIGURACAO, errorMessage = null) }
    }

    fun trocarObreiroNaPrevia(indiceEscala: Int, indiceItem: Int, novoObreiro: User?) {
        _uiState.update { state ->
            val novasPrevias = state.escalasPrevia.mapIndexed { eIdx, escala ->
                if (eIdx != indiceEscala) escala
                else {
                    val novosItens = escala.itens.mapIndexed { iIdx, item ->
                        if (iIdx == indiceItem) item.copy(obreiro = novoObreiro) else item
                    }
                    escala.copy(itens = novosItens)
                }
            }
            state.copy(
                escalasPrevia = novasPrevias,
                resumoDistribuicao = calcularResumo(novasPrevias)
            )
        }
    }

    fun removerCultoDaPrevia(indiceEscala: Int) {
        _uiState.update { state ->
            val novasPrevias = state.escalasPrevia.filterIndexed { idx, _ -> idx != indiceEscala }
            state.copy(
                escalasPrevia = novasPrevias,
                resumoDistribuicao = calcularResumo(novasPrevias)
            )
        }
    }

    fun publicarEscalas(igrejaId: String) {
        val previas = _uiState.value.escalasPrevia
        if (previas.isEmpty() || igrejaId.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPublicando = true, errorMessage = null) }
            try {
                previas.forEach { previa ->
                    val novaEscala = EscalaData(
                        data = previa.dataIso,
                        horario = previa.horario,
                        titulo = previa.titulo,
                        local = previa.local,
                        igrejaId = igrejaId
                    )

                    val itensData = previa.itens.map { item ->
                        ItemEscalaData(
                            nomeFuncao = item.nomeFuncao,
                            usuarioId = item.obreiro?.id,
                            statusPresenca = "PENDENTE"
                        )
                    }

                    val result = repository.criarEscala(novaEscala, itensData)
                    result.getOrThrow()

                    val dataFormatada = formatarDataParaExibicao(previa.dataIso)
                    itensData.forEach { item ->
                        item.usuarioId?.let { obreiroId ->
                            repository.enviarNotificacao(
                                NotificacaoData(
                                    igrejaId = igrejaId,
                                    usuarioIdDestino = obreiroId,
                                    roleDestino = "OBREIRO",
                                    titulo = "Você foi Escalado(a)! 📋",
                                    mensagem = "Você foi escalado(a) para o ${previa.titulo} no dia $dataFormatada às ${previa.horario} na função ${item.nomeFuncao}.",
                                    tipo = "NOVA_ESCALA"
                                )
                            )
                        }
                    }
                }

                _uiState.update { it.copy(isPublicando = false, isSuccess = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isPublicando = false,
                        errorMessage = e.message ?: "Erro ao publicar escalas geradas."
                    )
                }
            }
        }
    }

    private fun calcularResumo(previas: List<EscalaGeradaPrevia>): Map<String, Int> {
        val contagem = mutableMapOf<String, Int>()
        previas.forEach { escala ->
            escala.itens.forEach { item ->
                val nome = item.obreiro?.name ?: return@forEach
                contagem[nome] = (contagem[nome] ?: 0) + 1
            }
        }
        return contagem.entries
            .sortedByDescending { it.value }
            .associate { it.key to it.value }
    }
}
