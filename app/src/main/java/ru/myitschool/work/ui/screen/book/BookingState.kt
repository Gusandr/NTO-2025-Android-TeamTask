package ru.myitschool.work.ui.screen.book

import ru.myitschool.work.domain.model.Place
import java.time.LocalDate

sealed interface BookingState {
    data object Loading : BookingState
    data object Empty : BookingState
    data class Content(
        val dates: List<String>,
        val dateMapping: Map<String, LocalDate>,
        val places: Map<String, List<Place>>,
        val selectedDate: String,
        val selectedPlaceId: Int? = null,
        val currentPlaces: List<Place> = emptyList()
    ) : BookingState
    data class Error(val error: BookingError): BookingState
}