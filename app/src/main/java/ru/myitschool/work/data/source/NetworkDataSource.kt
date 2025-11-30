package ru.myitschool.work.data.source

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import ru.myitschool.work.core.Constants
import ru.myitschool.work.data.dto.BookRequest
import ru.myitschool.work.data.dto.BookingSlotsDto
import ru.myitschool.work.data.dto.UserInfoResponse
import ru.myitschool.work.data.dto.PlaceDto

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

    suspend fun checkAuth(code: String): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching {
            val response = client.get(getUrl(code, Constants.AUTH_URL))
            when (response.status) {
                HttpStatusCode.OK -> true
                HttpStatusCode.Unauthorized -> false
                else -> error("Ошибка сервера: ${response.status}")
            }
        }
    }

    suspend fun getUserInfo(code: String): Result<UserInfoResponse> = withContext(Dispatchers.IO) {
        runCatching {
            val response = client.get(getUrl(code, Constants.INFO_URL))

            when (response.status) {
                HttpStatusCode.OK -> response.body<UserInfoResponse>()
                HttpStatusCode.Unauthorized -> error("Ошибка авторизации (401)")
                else -> error("Ошибка загрузки профиля: ${response.status}")
            }
        }
    }

    suspend fun getAvailablePlaces(code: String): Result<BookingSlotsDto> =
        withContext(Dispatchers.IO) {
            runCatching {
                val response = client.get(getUrl(code, Constants.BOOKING_URL))

                when (response.status) {
                    HttpStatusCode.OK -> response.body<BookingSlotsDto>()
                    HttpStatusCode.Unauthorized -> error("Ошибка авторизации (401)")
                    else -> error("Ошибка получения мест: ${response.status}")
                }
            }
        }

    suspend fun bookPlace(code: String, date: String, placeId: Int): Result<Unit> = withContext(
        Dispatchers.IO
    ) {
        runCatching {
            val response = client.post(getUrl(code, Constants.BOOK_URL)) {
                contentType(ContentType.Application.Json)
                setBody(BookRequest(date, placeId))
            }

            when (response.status) {
                HttpStatusCode.Created, HttpStatusCode.OK -> Unit
                HttpStatusCode.Conflict -> error("Это место уже занято")
                HttpStatusCode.Unauthorized -> error("Ошибка авторизации (401)")
                else -> error("Ошибка бронирования: ${response.status} ${response.bodyAsText()}")
            }
        }
    }

    private fun getUrl(code: String, targetUrl: String) = "${Constants.HOST}/api/$code$targetUrl"
}