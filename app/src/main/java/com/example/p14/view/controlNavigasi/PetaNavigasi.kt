package com.example.p14.view.controlNavigasi

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.p14.view.DetailSiswaScreen
import com.example.p14.view.EditSiswaScreen
import com.example.p14.view.EntrySiswaScreen
import com.example.p14.view.HomeScreen
import com.example.p14.view.route.DestinasiDetail
import com.example.p14.view.route.DestinasiEdit
import com.example.p14.view.route.DestinasiEntry
import com.example.p14.view.route.DestinasiHome

@Composable
fun DataSiswaApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    HostNavigasi(
        navController = navController,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiHome.route,
        modifier = modifier
    ) {
        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = {
                    navController.navigate(DestinasiEntry.route) { launchSingleTop = true }
                },
                navigateToItemUpdate = { id ->
                    navController.navigate(
                        "${DestinasiDetail.route}/$id"
                    ) { launchSingleTop = true }
                }
            )
        }

        composable(DestinasiEntry.route) { entry ->
            EntrySiswaScreen(
                navigateBack = {
                    if (navController.currentBackStackEntry == entry) navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetail.itemIdArg) {
                    type = NavType.LongType
                }
            )
        ) { entry ->
            DetailSiswaScreen(
                navigateToEditItem = { id ->
                    navController.navigate(
                        "${DestinasiEdit.route}/$id"
                    ) { launchSingleTop = true }
                },
                navigateBack = {
                    if (navController.currentBackStackEntry == entry) navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEdit.itemIdArg) {
                    type = NavType.LongType
                }
            )
        ) { entry ->
            EditSiswaScreen(
                navigateBack = {
                    if (navController.currentBackStackEntry == entry) navController.popBackStack()
                },
                onNavigateUp = {
                    if (navController.currentBackStackEntry == entry) navController.navigateUp()
                }
            )
        }
    }
}
