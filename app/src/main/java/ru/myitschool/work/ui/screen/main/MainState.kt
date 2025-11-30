package ru.myitschool.work.ui.screen.main

sealed interface MainState {
    data object Loading : MainState
    data class Content(val profile: UserProfileUi) : MainState
    data class Error(val message: String) : MainState
}