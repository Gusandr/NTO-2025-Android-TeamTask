package ru.myitschool.work.ui.screen.book

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ru.myitschool.work.core.TestIds
import ru.myitschool.work.domain.model.Place
import ru.myitschool.work.ui.screen.ViewModelFactory
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    viewModel: BookingViewModel = viewModel(factory = ViewModelFactory.Factory),
    navController: NavController
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                BookingEvent.NavigationBack -> navController.popBackStack()
                BookingEvent.SuccessBooking -> {
                    Toast.makeText(context, "Успешно забронировано!", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }
                is BookingEvent.ShowError -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Бронирование") },
                navigationIcon = {
                    IconButton(
                        onClick = { viewModel.onIntent(BookingIntent.Back) },
                        modifier = Modifier.testTag(TestIds.Book.BACK_BUTTON)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when(val currentState = state) {
                BookingState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is BookingState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = currentState.message,
                            modifier = Modifier.testTag(TestIds.Book.ERROR),
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(
                            onClick = { viewModel.onIntent(BookingIntent.Refresh) },
                            modifier = Modifier.testTag(TestIds.Book.REFRESH_BUTTON)
                        ) {
                            Text("Обновить")
                        }
                    }
                }
                is BookingState.Content -> {
                    BookingContent(
                        state = currentState,
                        onDateSelected = { viewModel.onIntent(BookingIntent.SelectDate(it)) },
                        onPlaceSelected = { viewModel.onIntent(BookingIntent.SelectPlace(it)) },
                        onBookClicked = { viewModel.onIntent(BookingIntent.Book) }
                    )
                }
            }
        }
    }
}

@Composable
fun BookingContent(
    state: BookingState.Content,
    onDateSelected: (LocalDate) -> Unit,
    onPlaceSelected: (Int) -> Unit,
    onBookClicked: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(state.dates) { index, date ->
                DateItem(
                    date = date,
                    isSelected = date == state.selectedDate,
                    onClick = { onDateSelected(date) },
                    index = index
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.currentPlaces.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                Text(
                    text = "Всё забронировано",
                    modifier = Modifier.testTag(TestIds.Book.EMPTY)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(state.currentPlaces) { index, place ->
                    PlaceItem(
                        place = place,
                        isSelected = place.id == state.selectedPlaceId,
                        onClick = { onPlaceSelected(place.id) },
                        index = index
                    )
                }
            }
        }

        Button(
            onClick = onBookClicked,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag(TestIds.Book.BOOK_BUTTON),
            enabled = state.selectedPlaceId != null
        ) {
            Text("Забронировать")
        }
    }
}

val tabFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM")
@Composable
fun DateItem(date: LocalDate, isSelected: Boolean, onClick: () -> Unit, index: Int) {
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline

    Box(
        modifier = Modifier
            .testTag(TestIds.Book.getIdDateItemByPosition(index))
            .clickable(onClick = onClick)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = date.format(tabFormatter),
            modifier = Modifier.testTag(TestIds.Book.ITEM_DATE)
        )
    }
}

@Composable
fun PlaceItem(place: Place, isSelected: Boolean, onClick: () -> Unit, index: Int) {
    Row(
        modifier = Modifier
            .testTag(TestIds.Book.getIdPlaceItemByPosition(index))
            .fillMaxWidth()
            .selectable(
                selected = isSelected,
                onClick = onClick
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = place.name,
            modifier = Modifier
                .weight(1f)
                .testTag(TestIds.Book.ITEM_PLACE_TEXT)
        )
        RadioButton(
            selected = isSelected,
            onClick = null,
            modifier = Modifier.testTag(TestIds.Book.ITEM_PLACE_SELECTOR)
        )
    }
}