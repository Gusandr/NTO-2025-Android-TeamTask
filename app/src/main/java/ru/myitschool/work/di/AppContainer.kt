package ru.myitschool.work.di

import android.content.Context
import ru.myitschool.work.data.repo.AuthRepositoryImpl
import ru.myitschool.work.data.repo.WorkRepositoryImpl
import ru.myitschool.work.data.store.UserStore
import ru.myitschool.work.domain.repo.AuthRepository
import ru.myitschool.work.domain.repo.WorkRepository
import ru.myitschool.work.domain.usecase.BookPlaceUseCase
import ru.myitschool.work.domain.usecase.GetBookingSlotsUseCase
import ru.myitschool.work.domain.usecase.GetUserProfileUseCase
import ru.myitschool.work.domain.usecase.IsValidCodeUseCase
import ru.myitschool.work.domain.usecase.LoginUseCase
import ru.myitschool.work.domain.usecase.LogoutUseCase
import ru.myitschool.work.domain.usecase.ObserveAuthStatusUseCase

class AppContainer(context: Context) {

    private val userStore: UserStore by lazy {
        UserStore(context)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(userStore)
    }

    val workRepository: WorkRepository by lazy {
        WorkRepositoryImpl(authRepository)
    }

    val isValidCodeUseCase: IsValidCodeUseCase by lazy {
        IsValidCodeUseCase()
    }

    val loginUseCase: LoginUseCase by lazy {
        LoginUseCase(authRepository, isValidCodeUseCase)
    }

    val observeAuthStatusUseCase: ObserveAuthStatusUseCase by lazy {
        ObserveAuthStatusUseCase(authRepository)
    }

    val getUserProfileUseCase: GetUserProfileUseCase by lazy {
        GetUserProfileUseCase(workRepository)
    }

    val logoutUseCase: LogoutUseCase by lazy {
        LogoutUseCase(authRepository)
    }

    val getBookingSlotsUseCase: GetBookingSlotsUseCase by lazy {
        GetBookingSlotsUseCase(workRepository)
    }

    val bookPlaceUseCase: BookPlaceUseCase by lazy {
        BookPlaceUseCase(workRepository)
    }
}