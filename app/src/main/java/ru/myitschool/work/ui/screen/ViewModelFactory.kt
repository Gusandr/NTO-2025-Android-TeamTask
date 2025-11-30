package ru.myitschool.work.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import ru.myitschool.work.App
import ru.myitschool.work.domain.usecase.BookPlaceUseCase
import ru.myitschool.work.domain.usecase.GetBookingSlotsUseCase
import ru.myitschool.work.domain.usecase.GetUserProfileUseCase
import ru.myitschool.work.domain.usecase.LoginUseCase
import ru.myitschool.work.domain.usecase.LogoutUseCase
import ru.myitschool.work.domain.usecase.ObserveAuthStatusUseCase
import ru.myitschool.work.ui.screen.auth.AuthViewModel
import ru.myitschool.work.ui.screen.book.BookingViewModel
import ru.myitschool.work.ui.screen.main.MainViewModel

object ViewModelFactory {
    @Suppress("UNCHECKED_CAST")
    val Factory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            val application = checkNotNull(extras[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]) as App
            val container = application.container

            return when {
                modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                    AuthViewModel(
                        loginUseCase = LoginUseCase(
                            container.authRepository,
                            isValidCode = container.isValidCodeUseCase
                        ),
                        observeAuthStatusUseCase = ObserveAuthStatusUseCase(container.authRepository),
                        isValidCodeUseCase = container.isValidCodeUseCase
                    ) as T
                }
                modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                    MainViewModel(
                        getUserProfileUseCase = GetUserProfileUseCase(container.workRepository),
                        logoutUseCase = LogoutUseCase(container.authRepository)
                    ) as T
                }
                modelClass.isAssignableFrom(BookingViewModel::class.java) -> {
                    BookingViewModel(
                        getBookingSlotsUseCase = GetBookingSlotsUseCase(container.workRepository),
                        bookPlaceUseCase = BookPlaceUseCase(container.workRepository)
                    ) as T
                }
                else -> throw IllegalArgumentException("Unkown ViewModel: ${modelClass.name}")
            }
        }
    }
}