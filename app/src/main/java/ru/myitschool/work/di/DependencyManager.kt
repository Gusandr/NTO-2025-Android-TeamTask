package ru.myitschool.work.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import ru.myitschool.work.App
import ru.myitschool.work.core.Constants
import ru.myitschool.work.data.repo.AuthRepositoryImpl
import ru.myitschool.work.data.repo.WorkRepositoryImpl
import ru.myitschool.work.data.source.NetworkDataSourceImpl
import ru.myitschool.work.data.store.UserStore
import ru.myitschool.work.domain.usecase.*

object DependencyManager {

    private val jsonConfig = Json {
        isLenient = true
        ignoreUnknownKeys = true
    }

    private val httpClient by lazy {
        HttpClient(CIO) {
            install(HttpTimeout) {
                requestTimeoutMillis = 3000
                connectTimeoutMillis = 3000
                socketTimeoutMillis = 3000
            }
            install(ContentNegotiation) {
                json(jsonConfig)
            }
            defaultRequest {
                url(Constants.HOST)
            }
        }
    }

    private val networkDataSourceImpl by lazy {
        NetworkDataSourceImpl(httpClient)
    }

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