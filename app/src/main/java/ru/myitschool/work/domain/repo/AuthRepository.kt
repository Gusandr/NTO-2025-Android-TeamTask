package ru.myitschool.work.domain.repo

interface AuthRepository {
    suspend fun checkAndSave(code: String): Result<Boolean>
    fun getCode(): String?
    fun clear()
    fun hasSession(): Boolean
}