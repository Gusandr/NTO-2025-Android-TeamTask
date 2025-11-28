package ru.myitschool.work.data.repo

import ru.myitschool.work.data.dto.PlaceDto
import ru.myitschool.work.data.dto.UserInfoResponse
import ru.myitschool.work.data.source.NetworkDataSource
import ru.myitschool.work.domain.repo.AuthRepository
import ru.myitschool.work.domain.repo.WorkRepository

class WorkRepositoryImpl(
    private val authRepository: AuthRepository
) : WorkRepository {

    private fun getCodeOrError(): String {
        return authRepository.getCode() ?: error("Не авторизован (отсутствует код)")
    }

    override suspend fun getUserInfo(): Result<UserInfoResponse> = runCatching {
        NetworkDataSource.getUserInfo(getCodeOrError()).getOrThrow()
    }

    override suspend fun getAvailablePlaces(): Result<Map<String, List<PlaceDto>>> = runCatching {
        NetworkDataSource.getAvailablePlaces(getCodeOrError()).getOrThrow()
    }

    override suspend fun bookPlace(
        date: String,
        placeId: Int
    ): Result<Unit> = runCatching {
        NetworkDataSource.bookPlace(getCodeOrError(), date, placeId).getOrThrow()
    }
}