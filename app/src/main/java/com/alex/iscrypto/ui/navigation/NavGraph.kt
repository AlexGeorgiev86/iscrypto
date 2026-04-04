package com.alex.iscrypto.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.alex.iscrypto.ui.detail.TickerDetailScreen
import com.alex.iscrypto.ui.list.TickerListScreen

private const val ROUTE_LIST = "list"
private const val ROUTE_DETAIL = "detail/{symbol}"
private const val ARG_SYMBOL = "symbol"

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = ROUTE_LIST
    ) {
        composable(ROUTE_LIST) {
            TickerListScreen(
                onTickerClick = { symbol ->
                    navController.navigate("detail/$symbol")
                }
            )
        }
        composable(
            route = ROUTE_DETAIL,
            arguments = listOf(
                navArgument(ARG_SYMBOL) { type = NavType.StringType }
            )
        ) {
            TickerDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}