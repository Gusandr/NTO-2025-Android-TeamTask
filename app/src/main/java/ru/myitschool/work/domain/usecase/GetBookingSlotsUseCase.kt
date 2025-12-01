package ru.myitschool.work.domain.usecase

import ru.myitschool.work.domain.model.BookingSlots
import ru.myitschool.work.domain.repo.WorkRepository

class GetBookingSlotsUseCase(private val repository: WorkRepository) {
    suspend operator fun invoke(): Result<BookingSlots> {
        return repository.getBookingSlots().map { slots ->
            val sortedMap = slots.placesByDate.toSortedMap()
            BookingSlots(placesByDate = sortedMap)
        }
    }
}