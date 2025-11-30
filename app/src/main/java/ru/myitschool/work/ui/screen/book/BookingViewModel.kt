package ru.myitschool.work.ui.screen.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.myitschool.work.domain.repo.WorkRepository
import ru.myitschool.work.domain.usecase.BookPlaceUseCase
import ru.myitschool.work.domain.usecase.GetBookingSlotsUseCase
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class BookingViewModel(
    private val getBookingSlotsUseCase: GetBookingSlotsUseCase,
    private val bookPlaceUseCase: BookPlaceUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<BookingState>(BookingState.Loading)
    val uiState: StateFlow<BookingState> = _uiState.asStateFlow()

    private val _events = Channel<BookingEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        loadData()
    }

    fun onIntent(intent: BookingIntent) {
        when (intent) {
            is BookingIntent.SelectDate -> selectDate(intent.date)
            is BookingIntent.SelectPlace -> selectPlace(intent.placeId)
            BookingIntent.Book -> bookCurrentSelection()
            BookingIntent.Refresh -> loadData()
            BookingIntent.Back -> sendEvent(BookingEvent.NavigationBack)
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            _uiState.value = BookingState.Loading
            getBookingSlotsUseCase()
                .onSuccess { slots ->
                    if (slots.dates.isEmpty()) {
                        _uiState.value = BookingState.Error("Нет доступных дат для бронирования")
                    } else {
                        val firstDate = slots.dates.first()
                        _uiState.value = BookingState.Content(
                            dates = slots.dates,
                            placesByDate = slots.placesByDate,
                            selectedDate = firstDate,
                            currentPlaces = slots.placesByDate[firstDate] ?: emptyList(),
                            selectedPlaceId = null
                        )
                    }
                }
                .onFailure {
                    _uiState.value = BookingState.Error("Ошибка загрузки")
                }
        }
    }

    private fun selectDate(date: LocalDate) {
        _uiState.update { state ->
            if (state is BookingState.Content) {
                state.copy(
                    selectedDate = date,
                    currentPlaces = state.placesByDate[date] ?: emptyList(),
                    selectedPlaceId = null
                )
            } else {
                state
            }
        }
    }

    private fun selectPlace(placeId: Int) {
        _uiState.update { state ->
            if (state is BookingState.Content) {
                state.copy(
                    selectedPlaceId = placeId
                )
            } else {
                state
            }
        }
    }

    private fun bookCurrentSelection() {
        val state = _uiState.value as? BookingState.Content ?: return
        val placeId = state.selectedPlaceId ?: return

        val apiDateString = state.selectedDate.format(DateTimeFormatter.ISO_LOCAL_DATE)

        viewModelScope.launch {
            bookPlaceUseCase(apiDateString, placeId)
                .onSuccess {
                    _events.send(BookingEvent.SuccessBooking)
                }
                .onFailure { error ->
                    _events.send(BookingEvent.ShowError(error.message ?: "Ошибка бронирования"))
                }
        }
    }

    private fun sendEvent(event: BookingEvent) {
        viewModelScope.launch { _events.send(event) }
    }
}