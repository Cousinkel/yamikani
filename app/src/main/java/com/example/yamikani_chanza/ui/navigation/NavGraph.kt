package com.example.yamikani_chanza.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.yamikani_chanza.ui.screens.add_attraction.AddAttractionScreen
import com.example.yamikani_chanza.ui.screens.detail.DetailScreen
import com.example.yamikani_chanza.ui.screens.home.HomeScreen

@Composable
fun NavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                modifier = modifier,
                onAttractionClick = { attraction ->
                    navController.navigate(Screen.Detail.createRoute(attraction.id))
                },
                onAddAttractionClick = { // Add this
                    navController.navigate(Screen.AddAttraction.route)
                }
            )
        }
        composable(Screen.Detail.route) {
            val attractionId = it.arguments?.getString("attractionId") ?: ""
            DetailScreen(attractionId = attractionId)
        }
        composable(Screen.AddAttraction.route) { // Add this
            AddAttractionScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}