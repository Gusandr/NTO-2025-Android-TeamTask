package ru.myitschool.work.data.repo

import ru.myitschool.work.data.mapper.toDomain
import ru.myitschool.work.data.source.NetworkDataSource
import ru.myitschool.work.domain.model.BookingSlots
import ru.myitschool.work.domain.model.UserProfile
import ru.myitschool.work.domain.repo.AuthRepository
import ru.myitschool.work.domain.repo.WorkRepository

class WorkRepositoryImpl(
    private val authRepository: AuthRepository
) : WorkRepository {

    private suspend fun getCodeOrThrow(): String {
        return authRepository.getAuthToken()
            ?: throw IllegalStateException("Пользователь не авторизован")
    }

    override suspend fun getUserInfo(): Result<UserProfile> = runCatching {
        val code = getCodeOrThrow()
        NetworkDataSource.getUserInfo(code).getOrThrow().toDomain()
    }

    override suspend fun getBookingSlots(): Result<BookingSlots> = runCatching {
        val code= getCodeOrThrow()
        val placesMap = NetworkDataSource.getAvailablePlaces(code).getOrThrow()

        placesMap.toDomain()
    }

    override suspend fun bookPlace(
        date: String,
        placeId: Int
    ): Result<Unit> = runCatching {
        val code = getCodeOrThrow()
        NetworkDataSource.bookPlace(code, date, placeId).getOrThrow()
    }
}