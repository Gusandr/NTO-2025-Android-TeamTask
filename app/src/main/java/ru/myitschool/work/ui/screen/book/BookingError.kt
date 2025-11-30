package ru.myitschool.work.ui.screen.book

sealed interface BookingError {
    data object NoInternet : BookingError
    data object PlaceOccupied : BookingError
    data object Unknown : BookingError
    data object NoDates : BookingError
}