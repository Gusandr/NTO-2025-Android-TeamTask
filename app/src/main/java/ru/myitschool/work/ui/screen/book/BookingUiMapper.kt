package ru.myitschool.work.ui.screen.book

import ru.myitschool.work.R

fun BookingError.toUiTextId(): Int = when(this) {
    BookingError.NoInternet -> R.string.error_no_internet
    BookingError.PlaceOccupied -> R.string.error_place_occupied
    BookingError.NoDates -> R.string.error_no_dates
    BookingError.Unknown -> R.string.error_unknown
}