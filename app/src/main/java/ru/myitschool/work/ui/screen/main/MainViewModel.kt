package ru.myitschool.work.ui.screen.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import ru.myitschool.work.domain.exception.AuthorizationException
import ru.myitschool.work.domain.exception.NoInternetException
import ru.myitschool.work.domain.model.Booking
import ru.myitschool.work.domain.model.UserProfile
import ru.myitschool.work.domain.usecase.GetUserProfileUseCase
import ru.myitschool.work.domain.usecase.LogoutUseCase
import java.time.format.DateTimeFormatter

class MainViewModel(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MainState>(MainState.Loading)
    val uiState: StateFlow<MainState> = _uiState.asStateFlow()

    private val _actionFlow = Channel<MainAction>(Channel.BUFFERED)
    val actionFlow = _actionFlow.receiveAsFlow()

    private val uiDateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    init {
        fetchInfo()
    }

    fun onIntent(intent: MainIntent) {
        when (intent) {
            MainIntent.Refresh -> fetchInfo()
            MainIntent.Logout -> logout()
        }
    }

    fun fetchInfo() {
        viewModelScope.launch {
            _uiState.value = MainState.Loading
            getUserProfileUseCase()
                .onSuccess { profile ->
                    _uiState.value = MainState.Content(profile.toUiModel())
                }
                .onFailure { error ->
                    handleError(error)
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _actionFlow.send(MainAction.NavigateToAuth)
        }
    }

    private fun handleError(error: Throwable) {
        when (error) {
            is AuthorizationException -> {
                logout()
            }
            is NoInternetException -> {
                _uiState.value = MainState.Error("Отсутствует подключение к интернету")
            }
            else -> {
                _uiState.value = MainState.Error(error.message ?: "Не удалось загрузить данные")
            }
        }
    }

    private fun UserProfile.toUiModel(): UserProfileUi {
        return UserProfileUi(
            name = this.name,
            photoUrl = this.photoUrl,
            bookings = this.bookings.map { it.toUiModel() }
        )
    }

    private fun Booking.toUiModel(): BookingUi {
        return BookingUi(
            id = this.id,
            date = this.date.format(uiDateFormatter),
            place = this.place
        )
    }
}