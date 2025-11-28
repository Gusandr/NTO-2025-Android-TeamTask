package ru.myitschool.work.data.repo

import ru.myitschool.work.data.source.NetworkDataSource
import ru.myitschool.work.data.store.UserStore
import ru.myitschool.work.domain.repo.AuthRepository

class AuthRepositoryImpl(
    private val userStore: UserStore
) : AuthRepository {

    override suspend fun checkAndSave(text: String): Result<Boolean> {
        return NetworkDataSource.checkAuth(text).onSuccess { success ->
            if (success) {
                userStore.saveCode(text)
            }
        }
    }

    override fun getCode(): String? = codeCache

    override fun clear() {
        codeCache = null
        // TODO: DataStore clear
    }

    override fun hasSession(): Boolean = codeCache != null
}