package com.example.escaladeobreiros.login.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.escaladeobreiros.login.data.User
import com.example.escaladeobreiros.login.repository.LoginRepository
import com.example.escaladeobreiros.login.repository.LoginRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


data class LoginScreenUiState(
    val isLoading: Boolean = false,
    val loggedUser: User? = null,
    val errorMessage: String? = null
)

class LoginScreenViewModel(
    private val repository: LoginRepository = LoginRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginScreenUiState())
    val uiState: StateFlow<LoginScreenUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Preencha o e-mail e a senha.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = repository.loginUser(email.trim(), password)

            result.onSuccess { user ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loggedUser = user
                    )
                }
            }.onFailure { exception ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "E-mail ou senha incorretos."
                    )
                }
            }
        }
    }
}