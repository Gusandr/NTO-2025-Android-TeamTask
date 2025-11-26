package ru.myitschool.work.data.repo

import ru.myitschool.work.data.source.NetworkDataSource

object AuthRepository {

    private var codeCache: String? = null

    suspend fun checkAndSave(text: String): Result<Boolean> {
        return NetworkDataSource.checkAuth(text).onSuccess { success ->
            if (success) {
                codeCache = text
                // TODO: DataStore
            }
        }
    }

    fun getCode(): String? = codeCache

    fun clear() {
        codeCache = null
        // TODO: DataStore clear
    }
}