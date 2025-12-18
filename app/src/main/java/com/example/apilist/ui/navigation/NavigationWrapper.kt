// Kotlin
package com.example.apilist.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.apilist.ui.screens.DetailsScreen
import com.example.apilist.ui.screens.FavoritesScreen
import com.example.apilist.ui.screens.ListApiScreen
import com.example.apilist.ui.screens.SettingsScreen
import com.example.apilist.viewmodel.Screen1ViewModel

@Composable
fun NavigationWrapper(
    navController: NavHostController,
    viewModel: Screen1ViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Destinations.Pantalla1.route,
        modifier = modifier
    ) {
        composable(Destinations.Pantalla1.route) {
            ListApiScreen(viewModel, navController)
        }
        composable(Destinations.Pantalla2.route) {
            FavoritesScreen(viewModel, navController)
        }
        composable(Destinations.Pantalla3.route) {
            SettingsScreen(myViewModel = viewModel)
        }
        composable(Destinations.Pantalla11("").route) { backStackEntry ->
            val param = backStackEntry.arguments?.getString("myParameter") ?: ""
            DetailsScreen(viewModel) {
                navController.popBackStack()
            }
        }
    }
}