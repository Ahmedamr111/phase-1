package com.example.recipeapp.agent

import com.example.recipeapp.data.datastore.AppThemeMode
import com.example.recipeapp.data.datastore.UserPreferencesRepository
import com.example.recipeapp.data.local.entity.RecipeEntity
import com.example.recipeapp.data.repository.RecipeRepository
import com.example.recipeapp.ui.navigation.Screen
import kotlinx.coroutines.flow.first

/**
 * Executes parsed [AgentCommand] actions directly inside the Android application.
 */
class AgentActionExecutor(
    private val recipeRepository: RecipeRepository,
    private val preferencesRepository: UserPreferencesRepository
) {

    /**
     * Runs the given [command] and returns a short status badge describing what changed in the app.
     */
    suspend fun execute(
        command: AgentCommand,
        onNavigate: (String) -> Unit
    ): String? {
        return when (command) {
            is AgentCommand.None -> null

            is AgentCommand.ChangeTheme -> {
                val targetMode = when (command.mode.uppercase()) {
                    "DARK", "NIGHT", "BLACK" -> AppThemeMode.DARK
                    "LIGHT", "DAY", "WHITE" -> AppThemeMode.LIGHT
                    else -> AppThemeMode.SYSTEM
                }
                preferencesRepository.setThemeMode(targetMode)
                "App theme switched to ${targetMode.name}"
            }

            is AgentCommand.Navigate -> {
                val route = when (command.screen.uppercase()) {
                    "HOME" -> Screen.Home.route
                    "FAVORITES", "FAVORITE" -> Screen.Favorites.route
                    "SEARCH" -> Screen.Search.createRoute()
                    "SETTINGS" -> Screen.Settings.route
                    "ADD", "ADD_RECIPE" -> Screen.AddEditRecipe.createRoute()
                    else -> null
                }
                if (route != null) {
                    onNavigate(route)
                    "Navigated to ${command.screen.lowercase().replaceFirstChar { it.uppercase() }}"
                } else {
                    null
                }
            }

            is AgentCommand.SearchRecipes -> {
                onNavigate(Screen.Search.createRoute(command.query))
                "Opened Search for '${command.query}'"
            }

            is AgentCommand.ToggleFavorite -> {
                val allRecipes = recipeRepository.getAllRecipes().first()
                val match = allRecipes.firstOrNull {
                    it.title.contains(command.recipeTitle, ignoreCase = true)
                }
                if (match != null) {
                    val newStatus = !match.isFavorite
                    recipeRepository.toggleFavorite(match.id, newStatus)
                    if (newStatus) "Added '${match.title}' to Favorites"
                    else "Removed '${match.title}' from Favorites"
                } else {
                    "Recipe '${command.recipeTitle}' was not found in database"
                }
            }

            is AgentCommand.ImportOnlineMeal -> {
                val imported = recipeRepository.fetchAndSaveOnlineMeals(command.query)
                if (imported > 0) "Imported $imported recipe(s) for '${command.query}' from TheMealDB API"
                else "No new online recipes found for '${command.query}'"
            }

            is AgentCommand.AddRecipe -> {
                val entity = RecipeEntity(
                    title = command.title,
                    description = "Created by AI Chef Assistant",
                    category = command.category,
                    prepTimeMinutes = command.prepTimeMinutes,
                    servings = command.servings,
                    ingredients = command.ingredients.replace(",", "\n"),
                    instructions = command.instructions
                )
                recipeRepository.insertRecipe(entity)
                "Saved new recipe '${command.title}' to Room DB"
            }
        }
    }
}
