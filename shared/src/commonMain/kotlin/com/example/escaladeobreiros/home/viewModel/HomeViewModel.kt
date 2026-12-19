package com.example.escaladeobreiros.home.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.escaladeobreiros.escala.data.EscalaData
import com.example.escaladeobreiros.escala.data.ItemEscalaData
import com.example.escaladeobreiros.escala.data.NotificacaoData
import com.example.escaladeobreiros.escala.repository.EscalaRepository
import com.example.escaladeobreiros.escala.repository.EscalaRepositoryImpl
import com.example.escaladeobreiros.login.data.User
import com.example.escaladeobreiros.utils.formatarDataParaExibicao
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EscalaCompletaUi(
    val escalaData: EscalaData,
    val minhaFuncao: String? = null,
    val itensComObreiros: List<Pair<ItemEscalaData, User?>> = emptyList()
)

data class HomeUiState(
    val isLoading: Boolean = false,
    val escalasDoBanco: List<EscalaCompletaUi> = emptyList(),
    val obreirosDaIgreja: List<User> = emptyList(),
    val notificacoes: List<NotificacaoData> = emptyList(),
    val errorMessage: String? = null
)

class HomeViewModel(
    private val repository: EscalaRepository = EscalaRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var jaCarregouUmaVez = false

    fun carregarEscalasDaIgreja(igrejaId: String, usuarioLogado: User?, forcarRecarga: Boolean = false) {
        if (igrejaId.isBlank()) return

        val temDadosEmMemoria = _uiState.value.escalasDoBanco.isNotEmpty()

        viewModelScope.launch {
            if (!temDadosEmMemoria) {
                _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            }

            try {
                coroutineScope {
                    val deferredEscalas = async { repository.buscarEscalasComItensDaIgreja(igrejaId) }
                    val deferredObreiros = async { repository.buscarObreirosDaIgreja(igrejaId) }
                    val deferredNotificacoes = async { repository.buscarNotificacoes(igrejaId) }

                    val resultEscalas = deferredEscalas.await()
                    val resultObreiros = deferredObreiros.await()
                    val resultNotificacoes = deferredNotificacoes.await()

                    val listaObreiros = resultObreiros.getOrDefault(emptyList())
                    val obreirosMap = listaObreiros.associateBy { it.id }
                    val todasNotificacoes = resultNotificacoes.getOrDefault(emptyList())

                    // Filtra as notificações isoladas estritamente por perfil:
                    // GESTOR: Vê apenas confirmações e pedidos de substituição enviados pelos Obreiros
                    // OBREIRO: Vê apenas notificações de novas escalas em que ele próprio foi incluído
                    val notificacoesFiltradas = todasNotificacoes.filter { notif ->
                        if (usuarioLogado?.role == "GESTOR") {
                            notif.roleDestino == "GESTOR" || notif.tipo == "CONFIRMACAO" || notif.tipo == "IMPEDIMENTO"
                        } else {
                            val eParaEsteObreiro = notif.usuarioIdDestino == null ||
                                    notif.usuarioIdDestino.isBlank() ||
                                    notif.usuarioIdDestino.equals(usuarioLogado?.id, ignoreCase = true)
                            (notif.roleDestino == "OBREIRO" || notif.tipo == "NOVA_ESCALA") && eParaEsteObreiro
                        }
                    }

                    resultEscalas.onSuccess { escalasComItens ->
                        val listaCompleta = escalasComItens.map { escalaComItens ->
                            val itens = escalaComItens.itensEscala
                            val itemDoUsuario = itens.firstOrNull { it.usuarioId == usuarioLogado?.id }
                            val minhaFuncao = itemDoUsuario?.nomeFuncao

                            val itensMapeados = itens.map { item ->
                                Pair(item, obreirosMap[item.usuarioId])
                            }

                            val escalaData = EscalaData(
                                id = escalaComItens.id,
                                data = escalaComItens.data,
                                horario = escalaComItens.horario,
                                titulo = escalaComItens.titulo,
                                local = escalaComItens.local,
                                igrejaId = escalaComItens.igrejaId
                            )

                            EscalaCompletaUi(
                                escalaData = escalaData,
                                minhaFuncao = minhaFuncao,
                                itensComObreiros = itensMapeados
                            )
                        }

                        jaCarregouUmaVez = true

                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                escalasDoBanco = listaCompleta,
                                obreirosDaIgreja = listaObreiros,
                                notificacoes = notificacoesFiltradas
                            )
                        }
                    }.onFailure { err ->
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                errorMessage = if (!temDadosEmMemoria) err.message ?: "Erro ao carregar escalas." else null
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = if (!temDadosEmMemoria) e.message ?: "Erro de conexão." else null
                    )
                }
            }
        }
    }

    fun deletarEscala(escalaId: String, igrejaId: String, usuarioLogado: User?) {
        _uiState.update { state ->
            val atualizadas = state.escalasDoBanco.filter { it.escalaData.id != escalaId }
            state.copy(escalasDoBanco = atualizadas)
        }
        viewModelScope.launch {
            repository.deletarEscala(escalaId)
            carregarEscalasDaIgreja(igrejaId, usuarioLogado, forcarRecarga = true)
        }
    }

    fun confirmarPresenca(itemEscalaId: String, igrejaId: String, usuarioLogado: User?) {
        val escalaUi = _uiState.value.escalasDoBanco.find { ui ->
            ui.itensComObreiros.any { (item, _) -> item.id == itemEscalaId }
        }
        val escala = escalaUi?.escalaData
        val itemEscala = escalaUi?.itensComObreiros?.find { (item, _) -> item.id == itemEscalaId }?.first

        val dataFormatada = escala?.data?.let { formatarDataParaExibicao(it) } ?: ""
        val nomeObreiro = usuarioLogado?.name ?: ""

        val detalhesEscala = if (escala != null) {
            val tituloStr = if (escala.titulo.isNotBlank()) " \"${escala.titulo}\"" else ""
            val dataStr = if (dataFormatada.isNotBlank()) " no dia $dataFormatada" else ""
            val horaStr = if (escala.horario.isNotBlank()) " às ${escala.horario}" else ""
            val funcaoStr = if (!itemEscala?.nomeFuncao.isNullOrBlank()) " na função ${itemEscala.nomeFuncao}" else ""
            "$tituloStr$dataStr$horaStr$funcaoStr"
        } else ""

        atualizarStatusLocal(itemEscalaId, "CONFIRMADO")
        viewModelScope.launch {
            repository.atualizarPresenca(itemEscalaId, "CONFIRMADO")

            val notificacao = NotificacaoData(
                igrejaId = igrejaId,
                roleDestino = "GESTOR",
                titulo = "Presença Confirmada ✅",
                mensagem = "Obreiro(a) $nomeObreiro confirmou presença na escala$detalhesEscala.",
                tipo = "CONFIRMACAO"
            )
            repository.enviarNotificacao(notificacao)

            carregarEscalasDaIgreja(igrejaId, usuarioLogado, forcarRecarga = true)
        }
    }

    fun recusarPresenca(itemEscalaId: String, igrejaId: String, usuarioLogado: User?) {
        val escalaUi = _uiState.value.escalasDoBanco.find { ui ->
            ui.itensComObreiros.any { (item, _) -> item.id == itemEscalaId }
        }
        val escala = escalaUi?.escalaData
        val itemEscala = escalaUi?.itensComObreiros?.find { (item, _) -> item.id == itemEscalaId }?.first

        val dataFormatada = escala?.data?.let { formatarDataParaExibicao(it) } ?: ""
        val nomeObreiro = usuarioLogado?.name ?: ""

        val detalhesEscala = if (escala != null) {
            val tituloStr = if (escala.titulo.isNotBlank()) " \"${escala.titulo}\"" else ""
            val dataStr = if (dataFormatada.isNotBlank()) " no dia $dataFormatada" else ""
            val horaStr = if (escala.horario.isNotBlank()) " às ${escala.horario}" else ""
            val funcaoStr = if (!itemEscala?.nomeFuncao.isNullOrBlank()) " na função ${itemEscala.nomeFuncao}" else ""
            "$tituloStr$dataStr$horaStr$funcaoStr"
        } else ""

        atualizarStatusLocal(itemEscalaId, "IMPEDIDO")
        viewModelScope.launch {
            repository.atualizarPresenca(itemEscalaId, "IMPEDIDO")

            val notificacao = NotificacaoData(
                igrejaId = igrejaId,
                roleDestino = "GESTOR",
                titulo = "Solicitação de Substituição 🔴",
                mensagem = "Obreiro(a) $nomeObreiro informou que não poderá ir e solicitou substituição na escala$detalhesEscala.",
                tipo = "IMPEDIMENTO"
            )
            repository.enviarNotificacao(notificacao)

            carregarEscalasDaIgreja(igrejaId, usuarioLogado, forcarRecarga = true)
        }
    }

    fun marcarNotificacoesComoLidas(igrejaId: String, usuarioLogado: User?) {
        viewModelScope.launch {
            val naoLidas = _uiState.value.notificacoes.filter { !it.lida }
            naoLidas.forEach { notif ->
                notif.id?.let { repository.marcarComoLida(it) }
            }

            _uiState.update { state ->
                val atualizadas = state.notificacoes.map { it.copy(lida = true) }
                state.copy(notificacoes = atualizadas)
            }
        }
    }

    fun deletarNotificacao(notificacaoId: String) {
        _uiState.update { state ->
            val atualizadas = state.notificacoes.filter { it.id != notificacaoId }
            state.copy(notificacoes = atualizadas)
        }
        viewModelScope.launch {
            repository.deletarNotificacao(notificacaoId)
        }
    }

    private fun atualizarStatusLocal(itemEscalaId: String, novoStatus: String) {
        _uiState.update { currentState ->
            val novasEscalas = currentState.escalasDoBanco.map { escalaUi ->
                val novosItens = escalaUi.itensComObreiros.map { (item, obreiro) ->
                    if (item.id == itemEscalaId) {
                        Pair(item.copy(statusPresenca = novoStatus), obreiro)
                    } else {
                        Pair(item, obreiro)
                    }
                }
                escalaUi.copy(itensComObreiros = novosItens)
            }
            currentState.copy(escalasDoBanco = novasEscalas)
        }
    }
}
