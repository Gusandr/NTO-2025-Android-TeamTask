package ru.myitschool.work.ui.screen.book

import ru.myitschool.work.data.dto.PlaceDto

sealed interface BookingState {
    data object Loading : BookingState
    data class Content(
        val dates: List<String>,
        val placesByDate: Map<String, List<PlaceDto>>,
        val selectedDate: String,
        val currentPlaces: List<PlaceDto>,
        val selectedPlaceId: Int? = null
    ) : BookingState
    data class Error(val message: String): BookingState
}