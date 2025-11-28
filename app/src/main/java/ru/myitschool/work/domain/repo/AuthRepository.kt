package ru.myitschool.work.domain.repo

interface AuthRepository {
    suspend fun login(code: String): Result<Unit>
    suspend fun logout()
    fun isAuthorized(): Boolean
}