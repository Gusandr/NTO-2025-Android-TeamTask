package ru.myitschool.work.domain.usecase

import ru.myitschool.work.domain.repo.AuthRepository

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.logout()
}