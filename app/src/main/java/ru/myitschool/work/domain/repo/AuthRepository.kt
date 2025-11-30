package ru.myitschool.work.domain.repo

import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val authState: Flow<String?>
    suspend fun login(code: String): Result<Unit>
    suspend fun logout()
    suspend fun getAuthToken(): String?
}