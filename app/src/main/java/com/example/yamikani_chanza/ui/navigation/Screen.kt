package com.example.yamikani_chanza.ui.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Detail : Screen("detail/{attractionId}") {
        fun createRoute(attractionId: String) = "detail/$attractionId"
    }
    object AddAttraction : Screen("add_attraction")
}