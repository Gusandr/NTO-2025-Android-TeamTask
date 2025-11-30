package ru.myitschool.work.ui.screen.book

import ru.myitschool.work.domain.model.Place
import java.time.LocalDate

sealed interface BookingState {
    data object Loading : BookingState
    data class Content(
        val dates: List<String>,
        val dateMapping: Map<String, LocalDate>,
        val places: Map<String, List<Place>>,
        val selectedDate: String,
        val selectedPlaceId: Int? = null
    ) : BookingState {
        val currentPlaces: List<Place>
            get() = places[selectedDate] ?: emptyList()
    }
    data class Error(val error: BookingError): BookingState
}