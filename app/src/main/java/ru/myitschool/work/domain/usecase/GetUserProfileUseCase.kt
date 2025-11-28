package ru.myitschool.work.domain.usecase

import ru.myitschool.work.domain.model.UserProfile
import ru.myitschool.work.domain.repo.WorkRepository

class GetUserProfileUseCase(private val repository: WorkRepository) {
    suspend operator fun invoke(): Result<UserProfile> {
        return repository.getUserProfile().map { profile ->
            val sortedBookings = profile.bookings.sortedBy { it.date }
            profile.copy(bookings = sortedBookings)
        }
    }
}