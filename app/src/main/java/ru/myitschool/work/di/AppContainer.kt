package ru.myitschool.work.di

import android.content.Context
import ru.myitschool.work.data.repo.AuthRepositoryImpl
import ru.myitschool.work.data.repo.WorkRepositoryImpl
import ru.myitschool.work.data.store.UserStore
import ru.myitschool.work.domain.repo.AuthRepository
import ru.myitschool.work.domain.repo.WorkRepository
import ru.myitschool.work.domain.usecase.IsValidCodeUseCase

class AppContainer(context: Context) {

    private val userStore = UserStore(context)

    val isValidCodeUseCase = IsValidCodeUseCase()

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(userStore)
    }

    val workRepository: WorkRepository by lazy {
        WorkRepositoryImpl(authRepository)
    }
}