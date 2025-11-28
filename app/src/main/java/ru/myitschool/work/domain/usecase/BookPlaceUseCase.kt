package ru.myitschool.work.domain.usecase

import ru.myitschool.work.domain.repo.WorkRepository

class BookPlaceUseCase(private val repository: WorkRepository) {
    suspend operator fun invoke(date: String, placeId: Int): Result<Unit> {
        return repository.bookPlace(date, placeId)
    }
}