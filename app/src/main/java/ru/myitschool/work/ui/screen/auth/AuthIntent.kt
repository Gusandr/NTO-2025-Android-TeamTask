package ru.myitschool.work.ui.screen.auth

sealed interface AuthIntent {
    data class InputCode(val code: String): AuthIntent
    data object Submit: AuthIntent
}
