package ru.myitschool.work.ui.screen.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.myitschool.work.domain.repo.WorkRepository

class BookingViewModel(
    private val repository: WorkRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow<BookingState>(BookingState.Loading)
    val uiState: StateFlow<BookingState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<BookingEvent>()
    val events: SharedFlow<BookingEvent> = _events

    init {
        loadData()
    }

    private inline fun updateContent(block: (BookingState.Content) -> BookingState.Content) {
        _uiState.update { currState ->
            if (currState is BookingState.Content) {
                block(currState)
            } else {
                currState
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.value = BookingState.Loading
            repository.getAvailablePlaces()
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
        updateContent { state ->
            if (state.selectedDate == date) state
            else state.copy(
                selectedDate = date,
                currentPlaces = state.placesByDate[date] ?: emptyList(),
                selectedPlaceId = null
            )
        }
    }

    fun onPlaceSelected(placeId: Int) {
        updateContent { state ->
            state.copy(selectedPlaceId = placeId)
        }
    }

    fun onBookClicked() {
        val state = _uiState.value as? BookingState.Content ?: return
        val placeId = state.selectedPlaceId ?: return

        viewModelScope.launch {
            repository.bookPlace(state.selectedDate, placeId)
                .onSuccess {
                    _events.emit(BookingEvent.SuccessBooking)
                }
                .onFailure {
                    _uiState.value = BookingState.Error("Ошибка бронирования")
                }
        }
    }
}