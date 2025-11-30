package ru.myitschool.work.domain.usecase

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import ru.myitschool.work.domain.repo.AuthRepository

class ObserveAuthStatusUseCase(private val repository: AuthRepository) {
    operator fun invoke(): Flow<Boolean> {
        return repository.authState.map { code -> code != null }
    }
}