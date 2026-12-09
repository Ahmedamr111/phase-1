package com.example.recipeapp.domain

import com.example.recipeapp.data.local.entity.RecipeEntity
import com.example.recipeapp.data.repository.RecipeRepository

/**
 * Business logic service depending on [RecipeRepository] via constructor injection
 * so repository calls can be isolated and verified using Mockito in unit tests.
 */
class RecipeManagerService(
    private val repository: RecipeRepository
) {

    suspend fun addValidatedRecipe(recipe: RecipeEntity): Boolean {
        val isValid = RecipeValidator.validateRecipeInput(
            title = recipe.title,
            prepTimeText = recipe.prepTimeMinutes.toString(),
            servingsText = recipe.servings.toString()
        )
        if (!isValid) {
            return false
        }
        val insertedId = repository.insertRecipe(recipe)
        return insertedId > 0L
    }

    suspend fun toggleRecipeFavorite(recipeId: Int, currentlyFavorite: Boolean) {
        if (recipeId <= 0) return
        repository.toggleFavorite(recipeId, !currentlyFavorite)
    }

    suspend fun removeRecipe(recipe: RecipeEntity): Boolean {
        if (recipe.id <= 0) return false
        repository.deleteRecipe(recipe)
        return true
    }

    fun buildQuickSummary(recipe: RecipeEntity): String {
        return "${recipe.title} (${recipe.category}) - ${recipe.prepTimeMinutes} mins"
    }
}
