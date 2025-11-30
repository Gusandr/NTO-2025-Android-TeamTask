package ru.myitschool.work.data.mapper

import ru.myitschool.work.data.dto.BookingSlotsDto
import ru.myitschool.work.data.dto.PlaceDto
import ru.myitschool.work.data.dto.UserInfoResponse
import ru.myitschool.work.domain.model.Booking
import ru.myitschool.work.domain.model.BookingSlots
import ru.myitschool.work.domain.model.Place
import ru.myitschool.work.domain.model.UserProfile
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val backendFormatter = DateTimeFormatter.ISO_LOCAL_DATE

fun UserInfoResponse.toDomain(): UserProfile {
    val domainBookings = this.bookings.map { (dateString, dto) ->
        Booking(
            id = dto.id,
            date = LocalDate.parse(dateString, backendFormatter),
            place = dto.place
        )
    }
    return UserProfile(
        name = this.name,
        photoUrl = this.photoUrl,
        bookings = domainBookings
    )
}

fun PlaceDto.toDomain(): Place {
    return Place(
        id = this.id,
        name = this.placeName,
        isAvailable = true
    )
}

fun BookingSlotsDto.toDomain(): BookingSlots {
    val placesDomain = this.entries.associate { (dateString, dtos) ->
        val parsedDate = LocalDate.parse(dateString, backendFormatter)
        val domainPlaces = dtos.map { it.toDomain() }
        parsedDate to domainPlaces
    }

    return BookingSlots(
        dates = placesDomain.keys.sorted(),
        placesByDate = placesDomain
    )
}

fun LocalDate.toApiDate(): String {
    return this.format(backendFormatter)
}