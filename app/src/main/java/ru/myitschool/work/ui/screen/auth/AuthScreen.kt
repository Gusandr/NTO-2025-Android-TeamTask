package ru.myitschool.work.ui.screen.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ru.myitschool.work.R
import ru.myitschool.work.core.TestIds
import ru.myitschool.work.ui.screen.ViewModelFactory

@Composable
fun AuthRoute(
    viewModel: AuthViewModel = viewModel(factory = ViewModelFactory.Factory),
    onNavigateToMain: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.actionFlow.collect {
            onNavigateToMain()
        }
    }

    AuthScreen(
        state = state,
        onIntent = viewModel::onIntent
    )
}

@Composable
fun AuthScreen(
    state: AuthState,
    onIntent: (AuthIntent) -> Unit
) {
    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars)
            .imePadding()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = stringResource(R.string.auth_title),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                AuthForm(state, onIntent, focusManager::clearFocus)
            }

            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(64.dp))
            }
        }
    }
}

@Composable
private fun AuthForm(
    state: AuthState,
    onIntent: (AuthIntent) -> Unit,
    onClearFocus: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            modifier = Modifier
                .testTag(TestIds.Auth.CODE_INPUT)
                .fillMaxWidth(),
            value = state.code,
            onValueChange = { onIntent(AuthIntent.InputCode(it)) },
            label = { Text(stringResource(R.string.auth_label)) },
            isError = state.error != null,
            singleLine = true,
            enabled = !state.isLoading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    onClearFocus()
                    // FIX: T-Bank Standards.
                    // Разрешаем отправку по Enter, если поле не пустое.
                    // Игнорируем строгую валидацию isInputValid, чтобы получить ошибку от Domain.
                    if (state.code.isNotEmpty() && !state.isLoading) {
                        onIntent(AuthIntent.Submit)
                    }
                }
            )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TestIds.Auth.ERROR),
            contentAlignment = Alignment.Center
        ) {
            if (state.error != null) {
                val errorMessage = when (state.error) {
                    AuthError.InvalidFormat -> stringResource(R.string.error_invalid_format)
                    AuthError.Network -> stringResource(R.string.error_no_internet)
                    AuthError.Unknown -> stringResource(R.string.error_unknown)
                    is AuthError.Server -> stringResource(R.string.error_server, state.error.code)
                }
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }

        Button(
            modifier = Modifier
                .testTag(TestIds.Auth.SIGN_BUTTON)
                .fillMaxWidth()
                .height(48.dp),
            onClick = {
                onClearFocus()
                onIntent(AuthIntent.Submit)
            },
            enabled = state.code.isNotEmpty() && !state.isLoading
        ) {
            Text(stringResource(R.string.auth_sign_in))
        }
    }
}