package ru.myitschool.work.ui.screen.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import ru.myitschool.work.R
import ru.myitschool.work.core.TestIds
import ru.myitschool.work.ui.nav.MainScreenDestination
import ru.myitschool.work.ui.screen.ViewModelFactory

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = viewModel(factory = ViewModelFactory.Factory),
    navController: NavController
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.actionFlow.collect {
            navController.navigate(MainScreenDestination) {
                popUpTo(0)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(all = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.auth_title),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.size(24.dp))

        when (val currentState = state) {
            is AuthState.Data -> Content(viewModel, currentState)
            is AuthState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.size(64.dp)
                )
            }
        }
    }
}

@Composable
private fun Content(
    viewModel: AuthViewModel,
    state: AuthState.Data
) {
    state.error?.let { error ->
        val errorMessage = when(error) {
            AuthError.InvalidFormat -> stringResource(R.string.error_invalid_format)
            AuthError.Network -> stringResource(R.string.error_no_internet)
            AuthError.Unknown -> stringResource(R.string.error_unknown)
            is AuthError.Server -> stringResource(R.string.error_server, error.code)
        }

        Text(
            text = errorMessage,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.testTag(TestIds.Auth.ERROR)
        )
        Spacer(modifier = Modifier.size(8.dp))
    }

    TextField(
        modifier = Modifier
            .testTag(TestIds.Auth.CODE_INPUT)
            .fillMaxWidth(),
        value = state.code,
        onValueChange = { newCode ->
            viewModel.onIntent(AuthIntent.InputCode(newCode))
        },
        label = { Text(stringResource(R.string.auth_label)) },
        isError = state.error != null,
        singleLine = true
    )

    Spacer(modifier = Modifier.size(16.dp))

    Button(
        modifier = Modifier
            .testTag(TestIds.Auth.SIGN_BUTTON)
            .fillMaxWidth(),
        onClick = {
            viewModel.onIntent(AuthIntent.Submit)
        },
        enabled = state.isInputValid
    ) {
        Text(stringResource(R.string.auth_sign_in))
    }
}