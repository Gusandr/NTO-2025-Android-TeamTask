package ru.myitschool.work.domain.usecase

import ru.myitschool.work.domain.repo.AuthRepository

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(code: String): Result<Unit> {
        if (!IsValidCodeUseCase().invoke(code)) return Result.failure(IllegalArgumentException("Неккоректный код"))
        return repository.login(code)
    }
}