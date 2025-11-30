package ru.myitschool.work.ui.screen.book

import ru.myitschool.work.domain.model.Place

sealed interface BookingState {
    data object Loading : BookingState
    data class Content(
        val dates: List<String>,
        val placesByDate: Map<String, List<Place>>,
        val selectedDate: String,
        val currentPlaces: List<Place>,
        val selectedPlaceId: Int? = null
    ) : BookingState
    data class Error(val message: String): BookingState
}