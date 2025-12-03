package ru.myitschool.work.di

import ru.myitschool.work.App
import ru.myitschool.work.data.repo.AuthRepositoryImpl
import ru.myitschool.work.data.repo.WorkRepositoryImpl
import ru.myitschool.work.data.source.NetworkDataSourceImpl
import ru.myitschool.work.data.store.UserStore
import ru.myitschool.work.domain.usecase.*

object DependencyManager {
    private val networkDataSourceImpl by lazy { NetworkDataSourceImpl() }

    private val userStore by lazy {
        UserStore(App.context)
    }

    val authRepository by lazy {
        AuthRepositoryImpl(userStore, networkDataSourceImpl)
    }

    val workRepository by lazy {
        WorkRepositoryImpl(authRepository, networkDataSourceImpl)
    }

    val loginUseCase by lazy { LoginUseCase(authRepository, IsValidCodeUseCase()) }
    val observeAuthStatusUseCase by lazy { ObserveAuthStatusUseCase(authRepository) }
    val getUserProfileUseCase by lazy { GetUserProfileUseCase(workRepository) }
    val logoutUseCase by lazy { LogoutUseCase(authRepository) }
    val getBookingSlotsUseCase by lazy { GetBookingSlotsUseCase(workRepository) }
    val bookPlaceUseCase by lazy { BookPlaceUseCase(workRepository) }
    val isValidCodeUseCase by lazy { IsValidCodeUseCase() }
}