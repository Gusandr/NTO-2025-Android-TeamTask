package ru.myitschool.work.ui.screen.book

import androidx.compose.runtime.currentRecomposeScope
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ru.myitschool.work.data.dto.PlaceDto
import ru.myitschool.work.data.repo.AuthRepository
import ru.myitschool.work.data.source.NetworkDataSource

sealed interface BookingState {
    data object Loading : BookingState
    data class Content(
        val dates: List<String>,
        val placesByDate: Map<String, List<PlaceDto>>,
        val selectedDate: String,
        val currentPlaces: List<PlaceDto>,
        val selectedPlaceId: Int? = null
    ) : BookingState
    data class Error(val message: String): BookingState
}

sealed interface BookingEvent {
    data object NavigationBack : BookingEvent
    data object SuccessBooking : BookingEvent
}

class BookingViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<BookingState>(BookingState.Loading)
    val uiState: StateFlow<BookingState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<BookingEvent>()
    val events: SharedFlow<BookingEvent> = _events

    init {
        loadData()
    }

    fun loadData() {
        val code = AuthRepository.getCode() ?: return

        viewModelScope.launch {
            _uiState.value = BookingState.Loading
            NetworkDataSource.getAvailablePlaces(code)
                .onSuccess { map ->
                    val sortedDates = map.keys.sorted()

                    if (sortedDates.isEmpty()) {
                        _uiState.value = BookingState.Error("Нет доступных дат")
                    } else {
                        val firstDate = sortedDates.first()
                        _uiState.value = BookingState.Content(
                            dates = sortedDates,
                            placesByDate = map,
                            selectedDate = firstDate,
                            currentPlaces = map[firstDate] ?: emptyList()
                        )
                    }
                }
                .onFailure {
                    _uiState.value = BookingState.Error("Ошибка загрузки")
                }
        }
    }

    fun onDateSelected(date: String) {
        val currentState = _uiState.value as? BookingState.Content ?: return
        if (currentState.selectedDate == date) return

        _uiState.value = currentState.copy(
            selectedDate = date,
            currentPlaces = currentState.placesByDate[date] ?: emptyList(),
            selectedPlaceId = null
        )
    }

    fun onPlaceSelected(placeId: Int) {
        val currentState = _uiState.value as? BookingState.Content ?: return
        _uiState.value = currentState.copy(selectedPlaceId = placeId)
    }

    fun onBookClicked() {
        val currentState = _uiState.value as? BookingState.Content ?: return
        val placeId = currentState.selectedPlaceId ?: return
        val date = currentState.selectedDate
        val code = AuthRepository.getCode() ?: return

        viewModelScope.launch {
            NetworkDataSource.bookPlace(code, date, placeId)
                .onSuccess {
                    _events.emit(BookingEvent.SuccessBooking)
                }
                .onFailure {
                    _uiState.value = BookingState.Error("Ошибка бронирования")
                }
        }
    }
}