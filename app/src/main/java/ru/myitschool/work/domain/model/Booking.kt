package ru.myitschool.work.domain.model

import java.time.LocalDate

data class Booking(
    val id: Int? = null,
    val date: LocalDate,
    val place: String
)