package ru.myitschool.work.data.mapper

import ru.myitschool.work.data.dto.BookingSlotsDto
import ru.myitschool.work.data.dto.PlaceDto
import ru.myitschool.work.data.dto.UserInfoResponse
import ru.myitschool.work.domain.model.Booking
import ru.myitschool.work.domain.model.BookingSlots
import ru.myitschool.work.domain.model.Place
import ru.myitschool.work.domain.model.UserProfile

fun UserInfoResponse.toDomain(): UserProfile {
    val domainBookings = this.bookings.map { (date, dto) ->
        Booking(
            id = dto.id,
            date = date,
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
        name = this.placeId,
        isAvailable = true
    )
}

fun BookingSlotsDto.toDomain(): BookingSlots {
    val placesDomain = this.mapValues { (_, dtos) ->
        dtos.map { it.toDomain() }
    }
    return BookingSlots(
        dates = this.keys.toList(),
        placesByDate = placesDomain
    )
}