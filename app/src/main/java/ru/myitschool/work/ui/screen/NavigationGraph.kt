package ru.myitschool.work.ui.screen

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ru.myitschool.work.ui.nav.AuthScreenDestination
import ru.myitschool.work.ui.nav.BookScreenDestination
import ru.myitschool.work.ui.nav.MainScreenDestination
import ru.myitschool.work.ui.screen.auth.AuthRoute
import ru.myitschool.work.ui.screen.book.BookingRoute
import ru.myitschool.work.ui.screen.main.MainRoute

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        modifier = modifier,
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        navController = navController,
        startDestination = AuthScreenDestination,
    ) {
        composable<AuthScreenDestination> {
            AuthRoute(
                onNavigateToMain = {
                    navController.navigate(MainScreenDestination) {
                        popUpTo(AuthScreenDestination) { inclusive = true }
                    }
                }
            )
        }
        composable<MainScreenDestination> {
            MainRoute(
                onNavigateToAuth = {
                    navController.navigate(AuthScreenDestination) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateToBook = {
                    navController.navigate(BookScreenDestination)
                }
            )
        }
        composable<BookScreenDestination> {
            BookingRoute(
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}