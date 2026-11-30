package com.example.gasstation.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private val scheme = lightColorScheme(
    primary = Color(0xFF1E6F5C),
    onPrimary = Color.White,
    secondary = Color(0xFF8D6E63)
)

@Composable
fun App() {
    val nav = rememberNavController()
    MaterialTheme(colorScheme = scheme) {
        NavHost(nav, startDestination = "months") {
            // صفحه انتخاب ماه
            composable("months") {
                MonthSelectionScreen(
                    onMonthSelected = { year, month ->
                        nav.navigate("table/$year/$month")
                    }
                )
            }
            // صفحه جدول روزانه ماه
            composable(
                "table/{year}/{month}",
                arguments = listOf(
                    navArgument("year") { type = NavType.IntType },
                    navArgument("month") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val year = backStackEntry.arguments?.getInt("year") ?: 1403
                val month = backStackEntry.arguments?.getInt("month") ?: 1
                DailyTableScreen(
                    year = year,
                    month = month,
                    onBack = { nav.popBackStack() }
                )
            }
        }
    }
}
