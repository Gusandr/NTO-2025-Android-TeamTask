package ru.myitschool.work.ui.screen.book

sealed interface BookingEvent {
    data object NavigationBack : BookingEvent
    data object SuccessBooking : BookingEvent
    data class ShowError(val error: BookingError) : BookingEvent
}