package ru.myitschool.work.ui.screen.auth

sealed interface AuthState {
    object Loading : AuthState
    data class Data(
        val code: String = "",
        val error: AuthError? = null,
        val isInputValid: Boolean = false
    ) : AuthState
}