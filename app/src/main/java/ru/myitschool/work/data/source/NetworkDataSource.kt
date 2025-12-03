package ru.myitschool.work.data.source

import ru.myitschool.work.data.dto.BookingSlotsDto
import ru.myitschool.work.data.dto.UserInfoResponse

interface NetworkDataSource {
    suspend fun checkAuth(code: String): Result<Unit>
    suspend fun getUserInfo(code: String): Result<UserInfoResponse>
    suspend fun getAvailablePlaces(code: String): Result<BookingSlotsDto>
    suspend fun bookPlace(code: String, date: String, placeId: Int): Result<Unit>
}