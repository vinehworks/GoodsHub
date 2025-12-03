package com.example.goodshub.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.goodshub.ui.features.homeScreen.HomeScreen

@Composable
fun AppNavigationGraph(navController: NavHostController){
    NavHost(navController = navController , startDestination = Routes.Home.route) {
         composable(route = Routes.Home.route){
             HomeScreen()
         }
    }
}