package ru.myitschool.work.data.repo

import kotlinx.coroutines.flow.Flow
import ru.myitschool.work.data.source.NetworkDataSource
import ru.myitschool.work.data.store.UserStore
import ru.myitschool.work.domain.exception.InvalidCodeException
import ru.myitschool.work.domain.repo.AuthRepository

class AuthRepositoryImpl(
    private val userStore: UserStore
) : AuthRepository {

    override val authState: Flow<String?> = userStore.codeFlow

    override suspend fun login(code: String): Result<Unit> {
        return NetworkDataSource.checkAuth(code).mapCatching { success ->
            if (success) {
                userStore.saveCode(code)
            } else {
                throw InvalidCodeException()
            }
        }
    }

    override suspend fun logout() {
        userStore.clear()
    }

    override suspend fun getAuthToken(): String? {
        return userStore.getCodeSnapshot()
    }

}