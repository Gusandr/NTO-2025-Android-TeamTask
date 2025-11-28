package ru.myitschool.work.ui.screen.main

import ru.myitschool.work.data.dto.UserInfoResponse

sealed interface MainState {
    data object Loading : MainState
    data class Content(val info: UserInfoResponse) : MainState
    data class Error(val message: String) : MainState
}