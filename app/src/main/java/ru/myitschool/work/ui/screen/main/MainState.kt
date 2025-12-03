package ru.myitschool.work.ui.screen.main

data class MainState(
    val isLoading: Boolean = false,
    val profile: UserProfileUi? = null,
    val error: String? = null
)