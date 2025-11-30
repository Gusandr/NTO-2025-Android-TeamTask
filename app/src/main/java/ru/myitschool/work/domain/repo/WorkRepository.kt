package ru.myitschool.work.domain.repo

import ru.myitschool.work.domain.model.BookingSlots
import ru.myitschool.work.domain.model.UserProfile
import java.time.LocalDate

interface WorkRepository {
    suspend fun getUserInfo(): Result<UserProfile>
    suspend fun getBookingSlots(): Result<BookingSlots>
    suspend fun bookPlace(date: LocalDate, placeId: Int): Result<Unit>
}