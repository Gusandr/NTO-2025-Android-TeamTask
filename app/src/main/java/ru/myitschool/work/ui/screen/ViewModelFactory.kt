package ru.myitschool.work.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import ru.myitschool.work.App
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
                        loginUseCase = container.loginUseCase,
                        observeAuthStatusUseCase = container.observeAuthStatusUseCase,
                        isValidCodeUseCase = container.isValidCodeUseCase
                    ) as T
                }
                modelClass.isAssignableFrom(MainViewModel::class.java) -> {
                    MainViewModel(
                        getUserProfileUseCase = container.getUserProfileUseCase,
                        logoutUseCase = container.logoutUseCase
                    ) as T
                }
                modelClass.isAssignableFrom(BookingViewModel::class.java) -> {
                    BookingViewModel(
                        getBookingSlotsUseCase = container.getBookingSlotsUseCase,
                        bookPlaceUseCase = container.bookPlaceUseCase
                    ) as T
                }
                else -> throw IllegalArgumentException("Unkown ViewModel: ${modelClass.name}")
            }
        }
    }
}