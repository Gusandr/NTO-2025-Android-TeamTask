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
    private val authRepository: AuthRepository,
    private val networkDataSource: NetworkDataSource
) : WorkRepository {

    private suspend fun <T> authorizedCall(
        block: suspend (code: String) -> Result<T>
    ): Result<T> {
        val token = authRepository.getAuthToken() ?: return Result.failure(AuthorizationException())
        return block(token)
    }

    override suspend fun getUserInfo(): Result<UserProfile> = authorizedCall { code ->
        networkDataSource.getUserInfo(code).map { it.toDomain() }
    }

    override suspend fun getBookingSlots(): Result<BookingSlots> = authorizedCall { code ->
        networkDataSource.getAvailablePlaces(code).map { it.toDomain() }
    }

    override suspend fun bookPlace(date: LocalDate, placeId: Int): Result<Unit> = authorizedCall { code ->
        networkDataSource.bookPlace(code, date.toApiDate(), placeId)
    }
}