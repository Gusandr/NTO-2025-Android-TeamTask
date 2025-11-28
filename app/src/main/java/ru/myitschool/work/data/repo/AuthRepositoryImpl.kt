package ru.myitschool.work.data.repo

import ru.myitschool.work.data.source.NetworkDataSource
import ru.myitschool.work.domain.repo.AuthRepository

class AuthRepositoryImpl : AuthRepository {

    private var codeCache: String? = null

    override suspend fun checkAndSave(text: String): Result<Boolean> {
        return NetworkDataSource.checkAuth(text).onSuccess { success ->
            if (success) {
                codeCache = text
                // TODO: DataStore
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