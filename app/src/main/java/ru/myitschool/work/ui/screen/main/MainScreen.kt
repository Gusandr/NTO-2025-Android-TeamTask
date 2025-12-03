package ru.myitschool.work.ui.screen.main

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import ru.myitschool.work.R
import ru.myitschool.work.core.TestIds
import ru.myitschool.work.ui.screen.ViewModelFactory

@Composable
fun MainRoute(
    viewModel: MainViewModel = viewModel(factory = ViewModelFactory.Factory),
    onNavigateToAuth: () -> Unit,
    onNavigateToBook: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.onIntent(MainIntent.Refresh)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        viewModel.actionFlow.collect { action ->
            when (action) {
                MainAction.NavigateToAuth -> onNavigateToAuth()
            }
        }
    }

    MainScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onNavigateToBook = onNavigateToBook
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: MainState,
    onIntent: (MainIntent) -> Unit,
    onNavigateToBook: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets.systemBars,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(
                        onClick = { onIntent(MainIntent.Refresh) },
                        modifier = Modifier.testTag(TestIds.Main.REFRESH_BUTTON),
                        enabled = !state.isLoading
                    ) {
                        Icon(painterResource(R.drawable.ic_refresh), contentDescription = "Refresh Data")
                    }
                    IconButton(
                        onClick = { onIntent(MainIntent.Logout) },
                        modifier = Modifier.testTag(TestIds.Main.LOGOUT_BUTTON),
                        enabled = !state.isLoading
                    ) {
                        Icon(painterResource(R.drawable.ic_logout), contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            if (state.profile != null) {
                FloatingActionButton(
                    onClick = onNavigateToBook,
                    modifier = Modifier.testTag(TestIds.Main.ADD_BUTTON),
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(painterResource(R.drawable.ic_add), contentDescription = "Add Booking")
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            if (state.profile != null) {
                MainContent(state.profile)
            } else if (state.error != null) {
                ErrorView(
                    message = state.error,
                    onRetry = { onIntent(MainIntent.Refresh) }
                )
            }

            if (state.isLoading) {
                CircularProgressIndicator()
            }
        }
    }
}

@Composable
private fun ErrorView(message: String, onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.testTag(TestIds.Main.ERROR)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            modifier = Modifier.testTag(TestIds.Main.REFRESH_BUTTON)
        ) {
            Text(stringResource(R.string.main_retry))
        }
    }
}

@Composable
fun MainContent(profile: UserProfileUi) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            AsyncImage(
                model = profile.photoUrl,
                contentDescription = "Avatar of ${profile.name}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .testTag(TestIds.Main.PROFILE_IMAGE)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = profile.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag(TestIds.Main.PROFILE_NAME)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(R.string.main_your_bookings),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            itemsIndexed(
                items = profile.bookings
            ) { index, booking ->
                BookingItem(booking, index)
            }
        }
    }
}

@Composable
fun BookingItem(booking: BookingUi, index: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(TestIds.Main.getIdItemByPosition(index)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = booking.date,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.testTag(TestIds.Main.ITEM_DATE)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = booking.place,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.testTag(TestIds.Main.ITEM_PLACE)
            )
        }
    }
}