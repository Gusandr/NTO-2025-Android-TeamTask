package ru.myitschool.work.domain.model

import java.time.LocalDate

data class BookingSlots(
    val placesByDate: Map<LocalDate, List<Place>>
)