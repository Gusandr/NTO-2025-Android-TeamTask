package ru.myitschool.work.ui.screen.book

import ru.myitschool.work.domain.model.Place
import java.time.LocalDate

sealed interface BookingState {
    data object Loading : BookingState
    data class Content(
        val dates: List<LocalDate>,
        val placesByDate: Map<LocalDate, List<Place>>,
        val selectedDate: LocalDate,
        val currentPlaces: List<Place>,
        val selectedPlaceId: Int? = null
    ) : BookingState
    data class Error(val message: String): BookingState
}