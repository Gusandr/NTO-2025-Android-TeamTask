package ru.myitschool.work.domain.model

class UserProfile(
    val name: String,
    val photoUrl: String,
    val bookings: List<Booking>
)