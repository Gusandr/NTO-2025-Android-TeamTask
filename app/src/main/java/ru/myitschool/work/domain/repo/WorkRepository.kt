package ru.myitschool.work.domain.repo

import ru.myitschool.work.data.dto.PlaceDto
import ru.myitschool.work.data.dto.UserInfoResponse

interface WorkRepository {
    suspend fun getUserInfo(): Result<UserInfoResponse>
    suspend fun getAvailablePlaces(): Result<Map<String, List<PlaceDto>>>
    suspend fun bookPlace(date: String, placeId: Int): Result<Unit>
}