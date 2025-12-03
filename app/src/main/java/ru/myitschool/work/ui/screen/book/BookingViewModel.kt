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
import ru.myitschool.work.R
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

    private val _uiState = MutableStateFlow(BookingState(isLoading = true))
    val uiState: StateFlow<BookingState> = _uiState.asStateFlow()

    private val _events = Channel<BookingEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM")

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
            _uiState.update { it.copy(isLoading = true, error = null) }

            getBookingSlotsUseCase()
                .onSuccess { slots ->
                    val newState = mapSlotsToState(slots)
                    _uiState.value = newState
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = mapError(error)) }
                }
        }
    }

    private fun mapSlotsToState(slots: BookingSlots): BookingState {
        if (slots.placesByDate.isEmpty()) return BookingState(isLoading = false)

        val dates = slots.placesByDate.keys.map { it.format(dateFormatter) }
        val placesMap = slots.placesByDate.mapKeys { it.key.format(dateFormatter) }
        val firstDate = dates.first()

        return BookingState(
            isLoading = false,
            dates = dates,
            dateMapping = slots.placesByDate.entries.associate {
                it.key.format(dateFormatter) to it.key
            },
            places = placesMap,
            selectedDate = firstDate,
            currentPlaces = placesMap[firstDate] ?: emptyList()
        )
    }

    private fun selectDate(date: String) {
        _uiState.update { state ->
            state.copy(
                selectedDate = date,
                selectedPlaceId = null,
                currentPlaces = state.places[date] ?: emptyList()
            )
        }
    }

    private fun selectPlace(placeId: Int) {
        _uiState.update { state ->
            state.copy(selectedPlaceId = placeId)
        }
    }

    private fun bookCurrentSelection() {
        val state = _uiState.value
        val placeId = state.selectedPlaceId ?: return
        val dateString = state.selectedDate ?: return
        val realDate = state.dateMapping[dateString] ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) } // Блокируем UI

            bookPlaceUseCase(realDate, placeId)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(BookingEvent.SuccessBooking)
                }
                .onFailure { error ->
                    val mapErr = mapError(error)
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(BookingEvent.ShowError(mapErr))
                }
        }
    }

    private fun mapError(error: Throwable): BookingError {
        return when (error) {
            is NoInternetException -> BookingError.NoInternet
            is PlaceOccupiedException -> BookingError.PlaceOccupied
            else -> BookingError.Unknown
        }
    }

    private fun sendEvent(event: BookingEvent) {
        viewModelScope.launch { _events.send(event) }
    }
}

fun BookingError.toUiTextId(): Int = when(this) {
    BookingError.NoInternet -> R.string.error_no_internet
    BookingError.PlaceOccupied -> R.string.error_place_occupied
    BookingError.NoDates -> R.string.error_no_dates
    BookingError.Unknown -> R.string.error_unknown
}