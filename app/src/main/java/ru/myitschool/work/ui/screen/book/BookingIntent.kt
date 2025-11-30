package ru.myitschool.work.ui.screen.book

sealed interface BookingIntent {
    data class SelectDate(val date: String) : BookingIntent
    data class SelectPlace(val placeId: Int) : BookingIntent
    data object Book : BookingIntent
    data object Refresh : BookingIntent
    data object Back : BookingIntent
}