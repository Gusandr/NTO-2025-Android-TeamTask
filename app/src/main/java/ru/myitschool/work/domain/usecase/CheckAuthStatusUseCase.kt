package ru.myitschool.work.domain.usecase

import ru.myitschool.work.domain.repo.AuthRepository

class CheckAuthStatusUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Boolean = repository.isAuthorized()
}