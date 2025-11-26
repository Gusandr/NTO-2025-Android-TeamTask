package ru.myitschool.work.ui.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.myitschool.work.data.dto.UserInfoResponse
import ru.myitschool.work.data.repo.AuthRepository
import ru.myitschool.work.data.source.NetworkDataSource

sealed interface MainState {
    data object Loading : MainState
    data class Content(val info: UserInfoResponse) : MainState
    data class Error(val message: String) : MainState
}

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<MainState>(MainState.Loading)
    val uiState: StateFlow<MainState> = _uiState.asStateFlow()

    init {
        fetchInfo()
    }

    fun fetchInfo() {
        val code = AuthRepository.getCode()
        if (code == null) {
            _uiState.value = MainState.Error("Нет кода авторизации")
            return
        }

        viewModelScope.launch {
            _uiState.value = MainState.Loading
            NetworkDataSource.getUserInfo(code)
                .onSuccess { info ->
                    _uiState.value = MainState.Content(info)
                }
                .onFailure {
                    _uiState.value = MainState.Error("Error loading data")
                }
        }
    }

    fun logout() {
        AuthRepository.clear()
    }

}