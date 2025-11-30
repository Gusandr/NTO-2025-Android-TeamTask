package ru.myitschool.work.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UserInfoResponse(
    @SerialName("name") val name: String,
    @SerialName("photoUrl") val photoUrl: String,
    @SerialName("booking") val bookings: Map<String, BookingDto> = emptyMap()
)

@Serializable
data class BookingDto(
    @SerialName("id") val id: Int,
    @SerialName("place") val place: String
)

@Serializable
data class PlaceDto(
    @SerialName("id") val id: Int,
    @SerialName("place") val placeName: String
)

@Serializable
data class BookRequest(
    @SerialName("date") val date: String,
    @SerialName("placeID") val placeId: Int
)

typealias BookingSlotsDto = Map<String, List<PlaceDto>>