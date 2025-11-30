package ru.myitschool.work.domain.usecase

import ru.myitschool.work.domain.repo.WorkRepository
import java.time.LocalDate

class BookPlaceUseCase(private val repository: WorkRepository) {
    suspend operator fun invoke(date: LocalDate, placeId: Int): Result<Unit> {
        return repository.bookPlace(date, placeId)
    }
}