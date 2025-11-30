package ru.myitschool.work.ui.screen.main

sealed interface MainState {
    data object Loading : MainState
    data class Content(val profile: UserProfileUi) : MainState
    data class Error(val message: String) : MainState
}

data class UserProfileUi(
    val name: String,
    val photoUrl: String,
    val bookings: List<BookingUi>
)

data class BookingUi(
    val id: Int?,
    val date: String,
    val place: String
)