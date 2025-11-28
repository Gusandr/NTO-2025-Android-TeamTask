package ru.myitschool.work.ui.screen.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.myitschool.work.domain.usecase.CheckAndSaveAuthCodeUseCase
import ru.myitschool.work.domain.repo.AuthRepository

class AuthViewModel(
    authRepository: AuthRepository
) : ViewModel() {
    private val checkAndSaveAuthCodeUseCase by lazy { CheckAndSaveAuthCodeUseCase(authRepository) }
    private val _uiState = MutableStateFlow<AuthState>(AuthState.Data())
    val uiState: StateFlow<AuthState> = _uiState.asStateFlow()

    private val _actionFlow: MutableSharedFlow<Unit> = MutableSharedFlow()
    val actionFlow: SharedFlow<Unit> = _actionFlow

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.Send -> {
                viewModelScope.launch(Dispatchers.Default) {
                    val code = (uiState.value as? AuthState.Data)?.code ?: return@launch
                    _uiState.update { AuthState.Loading }
                    checkAndSaveAuthCodeUseCase.invoke(code).fold(
                        onSuccess = {
                            _actionFlow.emit(Unit)
                        },
                        onFailure = {
                            _actionFlow.emit(Unit)
                        }
                    )
                }
            }

            is AuthIntent.TextInput -> {
                _uiState.update { state ->
                    (state as? AuthState.Data)?.copy(code = intent.text, error = null) ?: AuthState.Data(code = intent.text)
                }
            }
        }
    }
}