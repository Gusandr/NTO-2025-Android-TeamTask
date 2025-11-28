package ru.myitschool.work.ui.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.myitschool.work.domain.repo.AuthRepository
import ru.myitschool.work.domain.repo.WorkRepository

class MainViewModel(
    private val authRepository: AuthRepository,
    private val workRepository: WorkRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<MainState>(MainState.Loading)
    val uiState: StateFlow<MainState> = _uiState.asStateFlow()

    init {
        fetchInfo()
    }

    fun fetchInfo() {
        if (!authRepository.hasSession()) {
            _uiState.value = MainState.Error("Нет кода авторизации")
            return
        }

        viewModelScope.launch {
            _uiState.value = MainState.Loading
            workRepository.getUserInfo()
                .onSuccess { info ->
                    _uiState.value = MainState.Content(info)
                }
                .onFailure {
                    _uiState.value = MainState.Error("Error loading data")
                }
        }
    }

    fun logout() {
        authRepository.clear()
    }

}