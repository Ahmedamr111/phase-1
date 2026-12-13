package com.example.recipeapp.ui.navigation

import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Screen routes and bottom navigation items.
 */
sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Search : Screen("search?query={query}") {
        fun createRoute(query: String = ""): String {
            return if (query.isNotBlank()) "search?query=${Uri.encode(query)}" else "search"
        }
    }
    data object AiChef : Screen("ai_chef")
    data object Favorites : Screen("favorites")
    data object Settings : Screen("settings")

    data object RecipeDetail : Screen("recipe_detail/{recipeId}") {
        fun createRoute(recipeId: Int): String = "recipe_detail/$recipeId"
    }

    data object AddEditRecipe : Screen("add_edit_recipe?recipeId={recipeId}") {
        fun createRoute(recipeId: Int? = null): String {
            return if (recipeId != null && recipeId > 0) {
                "add_edit_recipe?recipeId=$recipeId"
            } else {
                "add_edit_recipe"
            }
        }
    }
}

/**
 * Model representing bottom navigation destinations.
 */
data class BottomNavItem(
    val routePattern: String,
    val navigateRoute: String,
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(
        routePattern = Screen.Home.route,
        navigateRoute = Screen.Home.route,
        title = "Home",
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home
    ),
    BottomNavItem(
        routePattern = Screen.Search.route,
        navigateRoute = Screen.Search.createRoute(),
        title = "Search",
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search
    ),
    BottomNavItem(
        routePattern = Screen.AiChef.route,
        navigateRoute = Screen.AiChef.route,
        title = "AI Chef",
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    ),
    BottomNavItem(
        routePattern = Screen.Favorites.route,
        navigateRoute = Screen.Favorites.route,
        title = "Favorites",
        selectedIcon = Icons.Filled.Favorite,
        unselectedIcon = Icons.Outlined.FavoriteBorder
    ),
    BottomNavItem(
        routePattern = Screen.Settings.route,
        navigateRoute = Screen.Settings.route,
        title = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)
