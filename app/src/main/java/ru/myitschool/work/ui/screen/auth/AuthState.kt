package ru.myitschool.work.ui.screen.auth

data class AuthState(
    val code: String = "",
    val isLoading: Boolean = false,
    val error: AuthError? = null,
    val isInputValid: Boolean = false
)