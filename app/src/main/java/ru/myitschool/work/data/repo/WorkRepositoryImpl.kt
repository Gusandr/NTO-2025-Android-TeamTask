package ru.myitschool.work.data.repo

import ru.myitschool.work.data.mapper.toApiDate
import ru.myitschool.work.data.mapper.toDomain
import ru.myitschool.work.data.source.NetworkDataSource
import ru.myitschool.work.domain.exception.AuthorizationException
import ru.myitschool.work.domain.model.BookingSlots
import ru.myitschool.work.domain.model.UserProfile
import ru.myitschool.work.domain.repo.AuthRepository
import ru.myitschool.work.domain.repo.WorkRepository
import java.time.LocalDate

class WorkRepositoryImpl(
    private val authRepository: AuthRepository
) : WorkRepository {

    private suspend fun getCode(): Result<String> {
        val token = authRepository.getAuthToken()
        return if (token != null) {
            Result.success(token)
        } else {
            Result.failure(AuthorizationException())
        }
    }

    override suspend fun getUserInfo(): Result<UserProfile> {
        val code = getCode().getOrElse { return Result.failure(it) }
        return NetworkDataSource.getUserInfo(code)
            .map { response -> response.toDomain() }
    }

    override suspend fun getBookingSlots(): Result<BookingSlots> {
        val code = getCode().getOrElse { return Result.failure(it) }

        return NetworkDataSource.getAvailablePlaces(code)
            .map { dto -> dto.toDomain() }
    }

    override suspend fun bookPlace(date: LocalDate, placeId: Int): Result<Unit> {
        val code = getCode().getOrElse { return Result.failure(it) }

        return NetworkDataSource.bookPlace(code, date.toApiDate(), placeId)
    }
}