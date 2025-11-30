package ru.myitschool.work.ui.screen.main

data class UserProfileUi(
    val name: String,
    val photoUrl: String,
    val bookings: List<BookingUi>
)