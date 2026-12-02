package com.example.escaladeobreiros.escala.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.escaladeobreiros.escala.data.EscalaData
import com.example.escaladeobreiros.escala.data.ItemEscalaData
import com.example.escaladeobreiros.escala.repository.EscalaRepository
import com.example.escaladeobreiros.escala.repository.EscalaRepositoryImpl
import com.example.escaladeobreiros.login.data.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CriarEscalaUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val obreirosDaIgreja: List<User> = emptyList(),
    val errorMessage: String? = null
)

class CriarEscalaViewModel(
    private val repository: EscalaRepository = EscalaRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CriarEscalaUiState())
    val uiState: StateFlow<CriarEscalaUiState> = _uiState.asStateFlow()

    fun carregarObreiros(igrejaId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = repository.buscarObreirosDaIgreja(igrejaId)
            result.onSuccess { lista ->
                _uiState.update { it.copy(isLoading = false, obreirosDaIgreja = lista) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    fun salvarEscala(
        dataIso: String,
        horario: String,
        titulo: String,
        local: String,
        igrejaId: String,
        itensDaEscala: List<ItemEscalaData>
    ) {
        if (dataIso.isBlank() || titulo.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Preencha a data e o título do culto.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val novaEscala = EscalaData(
                data = dataIso,
                horario = horario,
                titulo = titulo,
                local = local,
                igrejaId = igrejaId
            )

            val result = repository.criarEscala(novaEscala, itensDaEscala)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Erro ao salvar escala."
                    )
                }
            }
        }
    }
}
