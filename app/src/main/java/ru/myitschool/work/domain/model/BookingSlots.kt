package ru.myitschool.work.domain.model

import java.time.LocalDate

data class BookingSlots(
    val dates: List<LocalDate>,
    val placesByDate: Map<LocalDate, List<Place>>
)