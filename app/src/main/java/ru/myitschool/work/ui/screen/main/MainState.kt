package ru.myitschool.work.ui.screen.main

import ru.myitschool.work.domain.model.UserProfile

sealed interface MainState {
    data object Loading : MainState
    data class Content(val profile: UserProfile) : MainState
    data class Error(val message: String) : MainState
}