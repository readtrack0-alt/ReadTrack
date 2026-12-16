package com.readtrack.app.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.readtrack.app.presentation.addedit.AddEditBookScreen
import com.readtrack.app.presentation.auth.AuthScreen
import com.readtrack.app.presentation.home.HomeScreen
import com.readtrack.app.presentation.settings.SettingsScreen
import com.readtrack.app.presentation.splash.SplashScreen
import com.readtrack.app.presentation.splash.SplashViewModel

@Composable
fun ReadTrackNavGraph() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Splash
    ) {

        composable<Splash> {
            val viewModel: SplashViewModel = viewModel()

            SplashScreen(
                viewModel = viewModel,
                onNavigateToHome = {
                    navController.navigate(Home) {
                        popUpTo<Splash> { inclusive = true }
                    }
                },
                onNavigateToAuth = {
                    navController.navigate(Auth) {
                        popUpTo<Splash> { inclusive = true }
                    }
                }
            )
        }

        composable<Auth> {
            AuthScreen(
                onAuthSuccess = {
                    navController.navigate(Home) {
                        popUpTo<Auth> { inclusive = true }
                    }
                }
            )
        }

        composable<Home> {
            HomeScreen(
                onAddClick = {
                    navController.navigate(AddEditBook())
                },
                onBookClick = { bookId ->
                    navController.navigate(AddEditBook(bookId))
                },
                onSettingsClick = {
                    navController.navigate(Settings)
                }
            )
        }

        composable<AddEditBook> { backStackEntry ->

            val args = backStackEntry.arguments
            val bookId = args?.getString("bookId")

            AddEditBookScreen(
                bookId = bookId,
                onSaved = {
                    navController.popBackStack()
                }
            )
        }

        composable<Settings> {
            SettingsScreen(
                onLogout = {
                    navController.navigate(Auth) {
                        popUpTo(0)
                    }
                }
            )
        }
    }
}