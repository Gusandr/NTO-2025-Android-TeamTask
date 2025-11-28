package ru.myitschool.work.di

import ru.myitschool.work.data.repo.AuthRepositoryImpl
import ru.myitschool.work.data.repo.WorkRepositoryImpl
import ru.myitschool.work.domain.repo.AuthRepository
import ru.myitschool.work.domain.repo.WorkRepository

class AppContainer {
    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl()
    }

    val workRepository: WorkRepository by lazy {
        WorkRepositoryImpl(authRepository)
    }
}