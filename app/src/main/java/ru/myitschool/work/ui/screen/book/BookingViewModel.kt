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
import ru.myitschool.work.domain.model.Place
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
            _uiState.update { BookingState.Loading }

            getBookingSlotsUseCase()
                .onSuccess { slots ->
                    val newState = mapSlotsToState(slots)
                    _uiState.update { newState }
                }
                .onFailure { error ->
                    _uiState.update { BookingState.Error(mapError(error)) }
                }
        }
    }

    private fun mapSlotsToState(slots: BookingSlots): BookingState {
        if (slots.placesByDate.isEmpty()) {
            return BookingState.Error(BookingError.NoDates)
        }

        val dateMapping = mutableMapOf<String, LocalDate>()
        val placesMap = mutableMapOf<String, List<Place>>()
        val formattedDates = mutableListOf<String>()

        slots.placesByDate.forEach { (date, places) ->
            val dateStr = date.format(dateFormatter)
            formattedDates.add(dateStr)
            dateMapping[dateStr] = date
            placesMap[dateStr] = places
        }

        val firstDate = formattedDates.first()

        return BookingState.Content(
            dates = formattedDates,
            dateMapping = dateMapping,
            places = placesMap,
            selectedDate = firstDate,
            selectedPlaceId = null,
            currentPlaces = placesMap[firstDate] ?: emptyList()
        )
    }

    private fun selectDate(date: String) {
        _uiState.update { state ->
            if (state is BookingState.Content) {
                state.copy(
                    selectedDate = date,
                    selectedPlaceId = null,
                    currentPlaces = state.places[date] ?: emptyList()
                )
            } else state
        }
    }

    private fun selectPlace(placeId: Int) {
        _uiState.update { state ->
            (state as? BookingState.Content)?.copy(selectedPlaceId = placeId) ?: state
        }
    }

    private fun bookCurrentSelection() {
        val state = _uiState.value as? BookingState.Content ?: return
        val placeId = state.selectedPlaceId ?: return
        val realDate = state.dateMapping[state.selectedDate] ?: return

        viewModelScope.launch {
            bookPlaceUseCase(realDate, placeId)
                .onSuccess { _events.send(BookingEvent.SuccessBooking) }
                .onFailure { error -> _events.send(BookingEvent.ShowError(mapError(error))) }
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