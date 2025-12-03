package ru.myitschool.work.data.repo

import kotlinx.coroutines.flow.Flow
import ru.myitschool.work.data.source.NetworkDataSource
import ru.myitschool.work.data.source.NetworkDataSourceImpl
import ru.myitschool.work.data.store.UserStore
import ru.myitschool.work.domain.repo.AuthRepository

class AuthRepositoryImpl(
    private val userStore: UserStore,
    private val networkDataSource: NetworkDataSource
) : AuthRepository {

    override val authState: Flow<String?> = userStore.codeFlow

    override suspend fun login(code: String): Result<Unit> {
        return networkDataSource.checkAuth(code).onSuccess {
            userStore.saveCode(code)
        }
    }

    override suspend fun logout() {
        userStore.clear()
    }

    override suspend fun getAuthToken(): String? {
        return userStore.getCodeSnapshot()
    }

}