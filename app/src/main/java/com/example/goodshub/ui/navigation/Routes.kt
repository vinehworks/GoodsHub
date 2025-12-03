package com.example.goodshub.ui.navigation

sealed class Routes(val route: String) {
    object Home: Routes("Home")
}