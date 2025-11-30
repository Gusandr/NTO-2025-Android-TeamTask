package ru.myitschool.work.domain.usecase

import ru.myitschool.work.domain.repo.AuthRepository

class LoginUseCase(
    private val repository: AuthRepository,
    private val isValidCode: IsValidCodeUseCase
) {

    suspend operator fun invoke(code: String): Result<Unit> {
        if (!isValidCode(code)) {
            return Result.failure(IllegalArgumentException("Неккоректный формат кода"))
        }
        return repository.login(code)
    }
}