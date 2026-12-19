package com.example.escaladeobreiros.login.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.escaladeobreiros.login.repository.LoginRepository
import com.example.escaladeobreiros.login.repository.LoginRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginRegisterUiState(
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class LoginRegisterViewModel(
    private val repository: LoginRepository = LoginRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginRegisterUiState())
    val uiState: StateFlow<LoginRegisterUiState> = _uiState.asStateFlow()

    // Cadastro para OBREIRO
    fun registerObreiro(name: String, email: String, password: String, codigoConvite: String, sexo: String) {
        if (name.isBlank() || email.isBlank() || password.isBlank() || codigoConvite.isBlank() || sexo.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Preencha todos os campos e selecione Homem ou Mulher.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = repository.registerObreiro(name, email, password, codigoConvite, sexo)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Erro ao realizar cadastro."
                    )
                }
            }
        }
    }

    // Cadastro para GESTOR
    fun registerGestor(
        nomeIgreja: String,
        name: String,
        email: String,
        password: String,
        codigoLicenca: String,
        sexo: String
    ) {
        if (nomeIgreja.isBlank() || name.isBlank() || email.isBlank() || password.isBlank() || codigoLicenca.isBlank() || sexo.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Preencha todos os campos e selecione Homem ou Mulher.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = repository.registerGestor(nomeIgreja, name, email, password, codigoLicenca, sexo)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message ?: "Erro ao realizar cadastro do gestor."
                    )
                }
            }
        }
    }
}