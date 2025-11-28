package ru.myitschool.work.domain.model

class BookingSlots(
    val dates: List<String?>,
    val placesByDate: Map<String, List<Place>>
)