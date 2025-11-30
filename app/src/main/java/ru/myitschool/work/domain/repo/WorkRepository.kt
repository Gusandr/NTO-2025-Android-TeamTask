package ru.myitschool.work.domain.repo

import ru.myitschool.work.domain.model.BookingSlots
import ru.myitschool.work.domain.model.UserProfile

interface WorkRepository {
    suspend fun getUserInfo(): Result<UserProfile>
    suspend fun getBookingSlots(): Result<BookingSlots>
    suspend fun bookPlace(date: String, placeId: Int): Result<Unit>
}