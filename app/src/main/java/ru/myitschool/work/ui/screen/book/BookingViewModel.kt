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

    private val tabFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM")

    private var dateMap: Map<String, LocalDate> = emptyMap()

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
                    val sortedDates = slots.placesByDate.keys.sorted()

                    if (sortedDates.isEmpty()) {
                        _uiState.value = BookingState.Error("Нет доступных дат")
                        return@onSuccess
                    }

                    dateMap = sortedDates.associateBy { it.format(tabFormatter) }

                    val formattedDates = dateMap.keys.toList()
                    val initialDate = formattedDates.first()

                    val placesUiMap = slots.placesByDate.mapKeys { (date, _) ->
                        date.format(tabFormatter)
                    }

                    _uiState.value = BookingState.Content(
                        dates = formattedDates,
                        placesByDate = placesUiMap,
                        selectedDate = initialDate,
                        currentPlaces = placesUiMap[initialDate] ?: emptyList(),
                        selectedPlaceId = null
                    )
                }
                .onFailure { error ->
                    val msg = when (error) {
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

        val realDate = dateMap[state.selectedDate] ?: run {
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