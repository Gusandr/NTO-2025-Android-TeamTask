package ru.myitschool.work.ui.screen.book

import ru.myitschool.work.domain.model.Place
import java.time.LocalDate

data class BookingState(
    val isLoading: Boolean = false,
    val dates: List<String> = emptyList(),
    val dateMapping: Map<String, LocalDate> = emptyMap(),
    val places: Map<String, List<Place>> = emptyMap(),
    val selectedDate: String? = null,
    val selectedPlaceId: Int? = null,
    val currentPlaces: List<Place> = emptyList(),
    val error: BookingError? = null
)