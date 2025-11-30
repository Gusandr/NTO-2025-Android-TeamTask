package ru.myitschool.work.data.repo

import ru.myitschool.work.data.mapper.toApiDate
import ru.myitschool.work.data.mapper.toDomain
import ru.myitschool.work.data.source.NetworkDataSource
import ru.myitschool.work.domain.model.BookingSlots
import ru.myitschool.work.domain.model.UserProfile
import ru.myitschool.work.domain.repo.AuthRepository
import ru.myitschool.work.domain.repo.WorkRepository
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class WorkRepositoryImpl(
    private val authRepository: AuthRepository
) : WorkRepository {

    private suspend fun getCodeOrThrow(): Result<String> {
        val token = authRepository.getAuthToken()
        return if (token != null) {
            Result.success(token)
        } else {
            Result.failure(IllegalStateException("Пользователь не авторизован"))
        }
    }

    override suspend fun getUserInfo(): Result<UserProfile> {
        return getCodeOrThrow().mapCatching { code ->
            NetworkDataSource.getUserInfo(code).getOrThrow()
        }.map { response ->
            response.toDomain()
        }
    }

    override suspend fun getBookingSlots(): Result<BookingSlots> {
       return getCodeOrThrow().mapCatching { code ->
           NetworkDataSource.getAvailablePlaces(code).getOrThrow()
       }.map { dto ->
           dto.toDomain()
       }
    }

    override suspend fun bookPlace(
        date: LocalDate,
        placeId: Int
    ): Result<Unit> {
        return getCodeOrThrow().mapCatching { code ->
            NetworkDataSource.bookPlace(code, date.toApiDate(), placeId).getOrThrow()
        }
    }
}