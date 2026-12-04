package com.example.escaladeobreiros.home.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.escaladeobreiros.escala.data.EscalaData
import com.example.escaladeobreiros.escala.data.ItemEscalaData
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
                    // Busca Paralela em Lote (1 única requisição HTTP para escalas + itens)
                    val deferredEscalas = async { repository.buscarEscalasComItensDaIgreja(igrejaId) }
                    val deferredObreiros = async { repository.buscarObreirosDaIgreja(igrejaId) }

                    val resultEscalas = deferredEscalas.await()
                    val resultObreiros = deferredObreiros.await()

                    val listaObreiros = resultObreiros.getOrDefault(emptyList())
                    val obreirosMap = listaObreiros.associateBy { it.id }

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
                                obreirosDaIgreja = listaObreiros
                            )
                        }
                    }.onFailure { e ->
                        // Fallback de segurança se a consulta JOIN de tabela não estiver disponível
                        val resultEscalasSimples = repository.buscarEscalasDaIgreja(igrejaId)
                        resultEscalasSimples.onSuccess { escalas ->
                            val listaCompleta = escalas.map { escala ->
                                val resultItens = repository.buscarItensDaEscala(escala.id ?: "")
                                val itens = resultItens.getOrDefault(emptyList())
                                val itemDoUsuario = itens.firstOrNull { it.usuarioId == usuarioLogado?.id }
                                val minhaFuncao = itemDoUsuario?.nomeFuncao
                                val itensMapeados = itens.map { item -> Pair(item, obreirosMap[item.usuarioId]) }

                                EscalaCompletaUi(escalaData = escala, minhaFuncao = minhaFuncao, itensComObreiros = itensMapeados)
                            }
                            jaCarregouUmaVez = true
                            _uiState.update { it.copy(isLoading = false, escalasDoBanco = listaCompleta, obreirosDaIgreja = listaObreiros) }
                        }.onFailure { err ->
                            _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Erro ao carregar escalas.") }
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Erro de conexão.") }
            }
        }
    }

    fun confirmarPresenca(itemEscalaId: String, igrejaId: String, usuarioLogado: User?) {
        viewModelScope.launch {
            repository.atualizarPresenca(itemEscalaId, "CONFIRMADO")
            carregarEscalasDaIgreja(igrejaId, usuarioLogado, forcarRecarga = true)
        }
    }

    fun recusarPresenca(itemEscalaId: String, igrejaId: String, usuarioLogado: User?) {
        viewModelScope.launch {
            repository.atualizarPresenca(itemEscalaId, "IMPEDIDO")
            carregarEscalasDaIgreja(igrejaId, usuarioLogado, forcarRecarga = true)
        }
    }
}
