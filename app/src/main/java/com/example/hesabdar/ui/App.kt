package com.example.hesabdar.ui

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
        NavHost(nav, startDestination = "companies") {
            composable("companies") {
                CompanyListScreen(onOpen = { id -> nav.navigate("company/$id") })
            }
            composable(
                "company/{id}",
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { back ->
                val id = back.arguments?.getLong("id") ?: 0L
                CompanyScreen(companyId = id, onBack = { nav.popBackStack() })
            }
        }
    }
}