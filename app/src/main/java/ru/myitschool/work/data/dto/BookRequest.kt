package ru.myitschool.work.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BookRequest(
    @SerialName("date") val date: String,
    @SerialName("placeID") val placeId: Int
)