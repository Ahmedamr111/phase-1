package com.example.recipeapp.domain

/**
 * Pure Kotlin validation and calculation helpers for recipes (unit-tested with JUnit 4).
 */
object RecipeValidator {

    fun isValidTitle(title: String): Boolean {
        return title.trim().length >= 2
    }

    fun isValidPrepTime(minutesText: String): Boolean {
        val minutes = minutesText.trim().toIntOrNull() ?: return false
        return minutes in 1..1440
    }

    fun isValidServings(servingsText: String): Boolean {
        val servings = servingsText.trim().toIntOrNull() ?: return false
        return servings in 1..100
    }

    fun validateRecipeInput(
        title: String,
        prepTimeText: String,
        servingsText: String
    ): Boolean {
        return isValidTitle(title) &&
            isValidPrepTime(prepTimeText) &&
            isValidServings(servingsText)
    }

    fun scaleIngredientAmount(baseAmount: Int, baseServings: Int, targetServings: Int): Int {
        require(baseServings > 0) { "Base servings must be positive" }
        require(targetServings > 0) { "Target servings must be positive" }
        return (baseAmount * targetServings) / baseServings
    }
}
