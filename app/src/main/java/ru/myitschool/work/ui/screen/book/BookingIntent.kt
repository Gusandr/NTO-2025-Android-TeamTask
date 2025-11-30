package ru.myitschool.work.ui.screen.book

import java.time.LocalDate

sealed interface BookingIntent {
    data class SelectDate(val date: LocalDate) : BookingIntent
    data class SelectPlace(val placeId: Int) : BookingIntent
    data object Book : BookingIntent
    data object Refresh : BookingIntent
    data object Back : BookingIntent
}