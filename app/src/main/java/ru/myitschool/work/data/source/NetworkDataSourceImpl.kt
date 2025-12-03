package ru.myitschool.work.data.source

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.appendPathSegments
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import ru.myitschool.work.core.Constants
import ru.myitschool.work.data.dto.BookRequest
import ru.myitschool.work.data.dto.BookingSlotsDto
import ru.myitschool.work.data.dto.UserInfoResponse
import ru.myitschool.work.domain.exception.AuthorizationException
import ru.myitschool.work.domain.exception.PlaceOccupiedException
import ru.myitschool.work.domain.exception.ServerException

class NetworkDataSourceImpl : NetworkDataSource {
    private val jsonConfig = Json {
        isLenient = true
        ignoreUnknownKeys = true
    }

    companion object {
        private const val BASE_URL = Constants.HOST
        private const val API_PREFIX = "api"
    }

    private val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(jsonConfig)
        }
        defaultRequest {
            url(BASE_URL)
        }
    }

    private suspend inline fun <reified T> HttpResponse.bodyOrException(): T {
        return when (status) {
            HttpStatusCode.OK, HttpStatusCode.Created -> body<T>()
            HttpStatusCode.Unauthorized -> throw AuthorizationException()
            HttpStatusCode.Conflict -> throw PlaceOccupiedException()
            else -> throw ServerException(status.value, "Server error")
        }
    }

    inline fun <T, R> T.runCatchingCancellable(block: T.() -> R): Result<R> {
        return try {
            Result.success(block())
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    override suspend fun checkAuth(code: String): Result<Unit> = runCatchingCancellable {
        val response = client.get {
            url.appendPathSegments(API_PREFIX, code, Constants.AUTH_URL)
        }
        when (response.status) {
            HttpStatusCode.OK -> Unit
            HttpStatusCode.Unauthorized, HttpStatusCode.NotFound -> throw AuthorizationException()
            else -> throw ServerException(response.status.value, "Auth check failed")
        }
    }

    override suspend fun getUserInfo(code: String): Result<UserInfoResponse> = runCatchingCancellable {
        client.get {
            url.appendPathSegments(API_PREFIX, code, Constants.INFO_URL)
        }.bodyOrException()
    }

    override suspend fun getAvailablePlaces(code: String): Result<BookingSlotsDto> = runCatchingCancellable {
        client.get {
            url.appendPathSegments(API_PREFIX, code, Constants.BOOKING_URL)
        }.bodyOrException()
    }

    override suspend fun bookPlace(code: String, date: String, placeId: Int): Result<Unit> =
        runCatchingCancellable {
            client.post {
                url.appendPathSegments(API_PREFIX, code, Constants.BOOK_URL)
                contentType(ContentType.Application.Json)
                setBody(BookRequest(date, placeId))
            }.bodyOrException()
        }
}