package ru.myitschool.work.ui.screen.book

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.myitschool.work.domain.exception.NoInternetException
import ru.myitschool.work.domain.exception.PlaceOccupiedException
import ru.myitschool.work.domain.model.BookingSlots
import ru.myitschool.work.domain.usecase.BookPlaceUseCase
import ru.myitschool.work.domain.usecase.GetBookingSlotsUseCase
import java.time.format.DateTimeFormatter

class BookingViewModel(
    private val getBookingSlotsUseCase: GetBookingSlotsUseCase,
    private val bookPlaceUseCase: BookPlaceUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<BookingState>(BookingState.Loading)
    val uiState: StateFlow<BookingState> = _uiState.asStateFlow()

    private val _events = Channel<BookingEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val tabFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM")

    private var originalSlots: BookingSlots? = null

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
                    originalSlots = slots

                    if (slots.dates.isEmpty()) {
                        _uiState.value = BookingState.Error("Нет доступных дат для бронирования")
                    } else {
                        val formattedDates = slots.dates.map { it.format(tabFormatter) }
                        val formattedPlaces = slots.placesByDate.mapKeys { it.key.format(tabFormatter) }
                        val firstDate = formattedDates.first()

                        _uiState.value = BookingState.Content(
                            dates = formattedDates,
                            placesByDate = formattedPlaces,
                            selectedDate = firstDate,
                            currentPlaces = formattedPlaces[firstDate] ?: emptyList(),
                            selectedPlaceId = null
                        )
                    }
                }
                .onFailure { error ->
                    val msg = when(error) {
                        is NoInternetException -> "Отсутствует интернет"
                        else -> "Ошибка загрузки данных"
                    }
                    _uiState.value = BookingState.Error(msg)
                }
        }
    }

    private fun selectDate(date: String) {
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

        val realDate = originalSlots?.dates?.find { it.format(tabFormatter) == state.selectedDate }

        if (realDate == null) {
            sendEvent(BookingEvent.ShowError("Ошибка даты"))
            return
        }

        viewModelScope.launch {
            bookPlaceUseCase(realDate, placeId)
                .onSuccess {
                    _events.send(BookingEvent.SuccessBooking)
                }
                .onFailure { error ->
                    val msg = when (error) {
                        is PlaceOccupiedException -> "Это место уже занято"
                        is NoInternetException -> "Отсутствует интернет"
                        else -> "Ошибка бронирования"
                    }
                    _events.send(BookingEvent.ShowError(msg))
                }
        }
    }

    private fun sendEvent(event: BookingEvent) {
        viewModelScope.launch { _events.send(event) }
    }
}