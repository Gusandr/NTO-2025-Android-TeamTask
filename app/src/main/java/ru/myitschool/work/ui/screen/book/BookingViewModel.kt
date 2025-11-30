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
                    _uiState.value = mapToState(slots)
                }
                .onFailure { error ->
                    _uiState.value = BookingState.Error(mapError(error))
                }
        }
    }

    private fun selectDate(date: String) {
        _uiState.update { state ->
            (state as? BookingState.Content)?.copy(
                selectedDate = date,
                selectedPlaceId = null
            ) ?: state
        }
    }

    private fun selectPlace(placeId: Int) {
        _uiState.update { state ->
            (state as? BookingState.Content)?.copy(
                selectedPlaceId = placeId
            ) ?: state
        }
    }

    private fun bookCurrentSelection() {
        val state = _uiState.value as? BookingState.Content ?: return
        val placeId = state.selectedPlaceId ?: return
        val realDate = state.dateMapping.getValue(state.selectedDate)

        viewModelScope.launch {
            bookPlaceUseCase(realDate, placeId)
                .onSuccess {
                    _events.send(BookingEvent.SuccessBooking)
                }
                .onFailure { error ->
                    _events.send(BookingEvent.ShowError(mapError(error)))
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

    private fun mapToState(slots: BookingSlots): BookingState {
        val sortedDates = slots.placesByDate.keys.sorted()

        if (sortedDates.isEmpty()) {
            return BookingState.Error(BookingError.NoDates)
        }

        val dateMapping = sortedDates.associateBy { it.format(tabFormatter) }
        val formattedDates = dateMapping.keys.toList()
        val placesMap = slots.placesByDate.mapKeys { (date, _) ->
            date.format(tabFormatter)
        }

        return BookingState.Content(
            dates = formattedDates,
            dateMapping = dateMapping,
            places = placesMap,
            selectedDate = formattedDates.first(),
            selectedPlaceId = null
        )
    }

    private fun sendEvent(event: BookingEvent) {
        viewModelScope.launch { _events.send(event) }
    }
}