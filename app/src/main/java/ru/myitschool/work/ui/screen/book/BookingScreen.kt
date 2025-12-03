package ru.myitschool.work.ui.screen.book

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import ru.myitschool.work.R
import ru.myitschool.work.core.TestIds
import ru.myitschool.work.domain.model.Place
import ru.myitschool.work.ui.screen.ViewModelFactory
@Composable
fun BookingRoute(
    viewModel: BookingViewModel = viewModel(factory = ViewModelFactory.Factory),
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                BookingEvent.NavigationBack -> onBack()
                BookingEvent.SuccessBooking -> onBack()
                is BookingEvent.ShowError -> {
                    val message = context.getString(event.error.toUiTextId())
                    scope.launch {
                        snackbarHostState.showSnackbar(message)
                    }
                }
            }
        }
    }

    BookingScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    state: BookingState,
    snackbarHostState: SnackbarHostState,
    onIntent: (BookingIntent) -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets.systemBars,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.book_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = { onIntent(BookingIntent.Back) },
                        modifier = Modifier.testTag(TestIds.Book.BACK_BUTTON)
                    ) {
                        // Используем XML вектор
                        Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Back")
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
            when (state) {
                BookingState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is BookingState.Error -> {
                    ErrorContent(
                        messageId = state.error.toUiTextId(),
                        onRefresh = { onIntent(BookingIntent.Refresh) }
                    )
                }
                is BookingState.Empty -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.book_empty),
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.testTag(TestIds.Book.EMPTY)
                        )
                    }
                }
                is BookingState.Content -> {
                    BookingContent(
                        state = state,
                        onDateSelected = { onIntent(BookingIntent.SelectDate(it)) },
                        onPlaceSelected = { onIntent(BookingIntent.SelectPlace(it)) },
                        onBookClicked = { onIntent(BookingIntent.Book) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ErrorContent(@StringRes messageId: Int, onRefresh: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(messageId),
            modifier = Modifier.testTag(TestIds.Book.ERROR),
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRefresh,
            modifier = Modifier.testTag(TestIds.Book.REFRESH_BUTTON)
        ) {
            Text(stringResource(R.string.book_refresh))
        }
    }
}

@Composable
fun BookingContent(
    state: BookingState.Content,
    onDateSelected: (String) -> Unit,
    onPlaceSelected: (Int) -> Unit,
    onBookClicked: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.book_select_date),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(
                items = state.dates
            ) { index, date ->
                FilterChip(
                    modifier = Modifier.testTag(TestIds.Book.getIdDateItemByPosition(index)),
                    selected = date == state.selectedDate,
                    onClick = { onDateSelected(date) },
                    label = {
                        Text(
                            text = date,
                            modifier = Modifier.testTag(TestIds.Book.ITEM_DATE)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.book_select_place),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            itemsIndexed(
                items = state.currentPlaces
            ) { index, place ->
                PlaceItem(
                    place = place,
                    isSelected = place.id == state.selectedPlaceId,
                    onClick = { onPlaceSelected(place.id) },
                    index = index
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Button(
            onClick = onBookClicked,
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestIds.Book.BOOK_BUTTON),
            enabled = state.selectedPlaceId != null
        ) {
            Text(stringResource(R.string.book_confirm))
        }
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
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = place.name,
            style = MaterialTheme.typography.bodyLarge,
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