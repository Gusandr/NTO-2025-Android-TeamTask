package ru.myitschool.work.domain.model

data class BookingSlots(
    val dates: List<String>,
    val placesByDate: Map<String, List<Place>>
)