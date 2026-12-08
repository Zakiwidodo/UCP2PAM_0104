package com.example.ucp2.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.ui.screen.DetailScreen
import com.example.ucp2.ui.screen.FormScreen
import com.example.ucp2.ui.screen.HomeScreen
import com.example.ucp2.ui.screen.LoginScreen
import com.example.ucp2.viewmodel.AuthViewModel
import com.example.ucp2.viewmodel.KatalogViewModel

sealed class Route(val path: String) {
    object Login : Route("login")
    object Home : Route("home")
    object Form : Route("form/{id}") {
        fun go(id: Int? = null) = "form/${id ?: -1}"
    }
    object Detail : Route("detail/{id}") {
        fun go(id: Int) = "detail/$id"
    }
}

@Composable
fun AppNavigation(
    start: String,
    authVm: AuthViewModel,
    katalogVm: KatalogViewModel
) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = start) {

        composable(Route.Login.path) {
            LoginScreen(authVm) {
                nav.navigate(Route.Home.path) {
                    popUpTo(Route.Login.path) { inclusive = true }
                }
            }
        }

        composable(Route.Home.path) {
            HomeScreen(katalogVm, authVm, nav)
        }

        composable(
            route = Route.Form.path,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            FormScreen(katalogVm, nav, entry.arguments?.getInt("id") ?: -1)
        }

        composable(
            route = Route.Detail.path,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            DetailScreen(katalogVm, nav, entry.arguments?.getInt("id") ?: -1)
        }
    }
}