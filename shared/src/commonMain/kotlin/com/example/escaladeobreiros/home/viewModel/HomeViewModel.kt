package com.example.escaladeobreiros.home.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.escaladeobreiros.escala.data.EscalaData
import com.example.escaladeobreiros.escala.data.ItemEscalaData
import com.example.escaladeobreiros.escala.data.NotificacaoData
import com.example.escaladeobreiros.escala.repository.EscalaRepository
import com.example.escaladeobreiros.escala.repository.EscalaRepositoryImpl
import com.example.escaladeobreiros.login.data.User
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
        // 💾 CACHE EM MEMÓRIA
        if (jaCarregouUmaVez && !forcarRecarga && _uiState.value.escalasDoBanco.isNotEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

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

                    // Filtra as notificações apropriadas para o perfil logado:
                    // GESTOR: Vê confirmações e pedidos de substituição
                    // OBREIRO: Vê avisos de novas escalas e convites
                    val notificacoesFiltradas = todasNotificacoes.filter { notif ->
                        if (usuarioLogado?.role == "GESTOR") {
                            notif.tipo == "CONFIRMACAO" || notif.tipo == "IMPEDIMENTO"
                        } else {
                            notif.tipo == "NOVA_ESCALA" || notif.tipo == "AVISO"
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
                        _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Erro ao carregar escalas.") }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Erro de conexão.") }
            }
        }
    }

    fun confirmarPresenca(itemEscalaId: String, igrejaId: String, usuarioLogado: User?) {
        atualizarStatusLocal(itemEscalaId, "CONFIRMADO")
        viewModelScope.launch {
            repository.atualizarPresenca(itemEscalaId, "CONFIRMADO")

            val notificacao = NotificacaoData(
                igrejaId = igrejaId,
                titulo = "Presença Confirmada ✅",
                mensagem = "Obreiro(a) ${usuarioLogado?.name ?: ""} confirmou presença na escala.",
                tipo = "CONFIRMACAO"
            )
            repository.enviarNotificacao(notificacao)

            carregarEscalasDaIgreja(igrejaId, usuarioLogado, forcarRecarga = true)
        }
    }

    fun recusarPresenca(itemEscalaId: String, igrejaId: String, usuarioLogado: User?) {
        atualizarStatusLocal(itemEscalaId, "IMPEDIDO")
        viewModelScope.launch {
            repository.atualizarPresenca(itemEscalaId, "IMPEDIDO")

            val notificacao = NotificacaoData(
                igrejaId = igrejaId,
                titulo = "Solicitação de Substituição 🔴",
                mensagem = "Obreiro(a) ${usuarioLogado?.name ?: ""} informou que não poderá ir e solicitou substituição na escala.",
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
