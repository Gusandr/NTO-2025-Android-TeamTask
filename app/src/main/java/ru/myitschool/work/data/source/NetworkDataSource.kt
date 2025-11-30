package ru.myitschool.work.data.source

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okio.IOException
import ru.myitschool.work.core.Constants
import ru.myitschool.work.data.dto.BookRequest
import ru.myitschool.work.data.dto.BookingSlotsDto
import ru.myitschool.work.data.dto.UserInfoResponse
import ru.myitschool.work.domain.exception.AuthorizationException
import ru.myitschool.work.domain.exception.NoInternetException
import ru.myitschool.work.domain.exception.PlaceOccupiedException
import ru.myitschool.work.domain.exception.ServerException
import java.net.ConnectException
import java.net.UnknownHostException
import kotlin.coroutines.cancellation.CancellationException

object NetworkDataSource {
    private val client by lazy {
        HttpClient(CIO) {
            install(ContentNegotiation) {
                json(
                    Json {
                        isLenient = true
                        ignoreUnknownKeys = true
                        explicitNulls = false
                        encodeDefaults = true
                    }
                )
            }
        }
    }

    private suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> =
        withContext(Dispatchers.IO) {
            try {
                Result.success(block())
            } catch (e: IOException) {
                if (e is UnknownHostException || e is ConnectException) {
                    Result.failure(NoInternetException(e))
                } else {
                    Result.failure(e)
                }
            } catch (e: Exception) {
                if (e is CancellationException) throw e
                Result.failure(e)
            }
        }

    suspend fun checkAuth(code: String): Result<Boolean> = safeApiCall {
        val response = client.get(getUrl(code, Constants.AUTH_URL))
        when (response.status) {
            HttpStatusCode.OK -> true
            HttpStatusCode.Unauthorized -> false
            else -> throw ServerException(response.status.value, "Авторизация завершилась ошибкой")
        }
    }

    suspend fun getUserInfo(code: String): Result<UserInfoResponse> = safeApiCall {
        val response = client.get(getUrl(code, Constants.INFO_URL))
        when (response.status) {
            HttpStatusCode.OK -> response.body<UserInfoResponse>()
            HttpStatusCode.Unauthorized -> throw AuthorizationException()
            else -> throw ServerException(
                response.status.value,
                "Получение информации о пользователе завершилось ошибкой"
            )
        }
    }

    suspend fun getAvailablePlaces(code: String): Result<BookingSlotsDto> = safeApiCall {
        val response = client.get(getUrl(code, Constants.BOOKING_URL))

        when (response.status) {
            HttpStatusCode.OK -> response.body<BookingSlotsDto>()
            HttpStatusCode.Unauthorized -> throw AuthorizationException()
            else -> throw ServerException(
                response.status.value,
                "Получение информации о доступных местах завершилось ошибкой"
            )
        }
    }

    suspend fun bookPlace(code: String, date: String, placeId: Int): Result<Unit> = safeApiCall {
        val response = client.post(getUrl(code, Constants.BOOK_URL)) {
            contentType(ContentType.Application.Json)
            setBody(BookRequest(date, placeId))
        }

        when (response.status) {
            HttpStatusCode.Created, HttpStatusCode.OK -> Unit
            HttpStatusCode.Conflict -> PlaceOccupiedException()
            HttpStatusCode.Unauthorized -> throw AuthorizationException()
            else -> throw ServerException(
                response.status.value,
                "Бронирование завершилось ошибкой"
            )
        }
    }

    private fun getUrl(code: String, targetUrl: String) = "${Constants.HOST}/api/$code$targetUrl"
}