package ru.myitschool.work.ui.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.myitschool.work.domain.repo.AuthRepository
import ru.myitschool.work.domain.repo.WorkRepository
import ru.myitschool.work.domain.usecase.GetUserProfileUseCase
import ru.myitschool.work.domain.usecase.LogoutUseCase

class MainViewModel(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MainState>(MainState.Loading)
    val uiState: StateFlow<MainState> = _uiState.asStateFlow()

    private val _actionFlow = Channel<MainAction>(Channel.BUFFERED)
    val actionFlow = _actionFlow.receiveAsFlow()

    init {
        fetchInfo()
    }

    fun onIntent(intent: MainIntent) {
        when (intent) {
            MainIntent.Refresh -> fetchInfo()
            MainIntent.Logout -> logout()
        }
    }

    fun fetchInfo() {
        viewModelScope.launch {
            _uiState.value = MainState.Loading
            getUserProfileUseCase()
                .onSuccess { info ->
                    _uiState.value = MainState.Content(info)
                }
                .onFailure { error ->
                    _uiState.value = MainState.Error(error.message ?: "Не удалось загрузить данные")
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _actionFlow.send(MainAction.NavigateToAuth)
        }
    }

}