package ru.myitschool.work.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.myitschool.work.domain.exception.InvalidCodeException
import ru.myitschool.work.domain.exception.NoInternetException
import ru.myitschool.work.domain.exception.ServerException
import ru.myitschool.work.domain.usecase.IsValidCodeUseCase
import ru.myitschool.work.domain.usecase.LoginUseCase
import ru.myitschool.work.domain.usecase.ObserveAuthStatusUseCase

class AuthViewModel(
    private val loginUseCase: LoginUseCase,
    private val observeAuthStatusUseCase: ObserveAuthStatusUseCase,
    private val isValidCodeUseCase: IsValidCodeUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<AuthState>(AuthState.Data())
    val uiState: StateFlow<AuthState> = _uiState.asStateFlow()

    private val _actionFlow = Channel<Unit>(Channel.BUFFERED)
    val actionFlow = _actionFlow.receiveAsFlow()

    init {
        observeAuthStatus()
    }

    private fun observeAuthStatus() {
        viewModelScope.launch {
            observeAuthStatusUseCase().collect { isAuthorized ->
                if (isAuthorized) {
                    _actionFlow.send(Unit)
                }
            }
        }
    }

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.InputCode -> handleInputCode(intent.code)
            AuthIntent.Submit -> login()
        }
    }

    private fun handleInputCode(newCode: String) {
        val isValid = isValidCodeUseCase(newCode)

        _uiState.update { currState ->
            if (currState is AuthState.Data) {
                currState.copy(
                    code = newCode,
                    error = null,
                    isInputValid = isValid
                )
            } else {
                AuthState.Data(
                    code = newCode,
                    isInputValid = isValid
                )
            }
        }
    }

    private fun login() {
        val currState = _uiState.value as? AuthState.Data ?: return
        val code = currState.code

        viewModelScope.launch {
            _uiState.update { AuthState.Loading }

            loginUseCase(code)
                .onSuccess {
                    /* no-op */
                }
                .onFailure { error ->
                    val errorMessage = when(error) {
                        is InvalidCodeException -> "Неверный формат кода"
                        is NoInternetException -> "Нет интернета"
                        is ServerException -> "Ошибка сервера: ${error.code}"
                        else -> "Неверный код или ошибка сервера"
                    }
                    _uiState.update {
                        AuthState.Data(code = code, error = errorMessage, isInputValid = true)
                    }
                }
        }
    }
}