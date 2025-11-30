package ru.myitschool.work.ui.screen.auth

sealed interface AuthError {
    data object Network : AuthError
    data object InvalidFormat : AuthError
    data object Unknown : AuthError
    data class Server(val code: Int) : AuthError
}