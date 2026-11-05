package com.example.recipeapp.data.remote

import com.example.recipeapp.data.local.entity.RecipeEntity

/**
 * Response wrapper returned by TheMealDB REST API (https://www.themealdb.com/api/json/v1/1/).
 */
data class MealResponse(
    val meals: List<MealDto>?
)

/**
 * Data Transfer Object representing a single meal from TheMealDB API.
 */
data class MealDto(
    val idMeal: String?,
    val strMeal: String?,
    val strCategory: String?,
    val strArea: String?,
    val strInstructions: String?,
    val strMealThumb: String?,
    val strYoutube: String?,
    val strSource: String?,
    val strIngredient1: String? = null,
    val strIngredient2: String? = null,
    val strIngredient3: String? = null,
    val strIngredient4: String? = null,
    val strIngredient5: String? = null,
    val strIngredient6: String? = null,
    val strIngredient7: String? = null,
    val strIngredient8: String? = null,
    val strIngredient9: String? = null,
    val strIngredient10: String? = null,
    val strMeasure1: String? = null,
    val strMeasure2: String? = null,
    val strMeasure3: String? = null,
    val strMeasure4: String? = null,
    val strMeasure5: String? = null,
    val strMeasure6: String? = null,
    val strMeasure7: String? = null,
    val strMeasure8: String? = null,
    val strMeasure9: String? = null,
    val strMeasure10: String? = null
) {
    fun toRecipeEntity(): RecipeEntity {
        val pairs = listOf(
            strIngredient1 to strMeasure1,
            strIngredient2 to strMeasure2,
            strIngredient3 to strMeasure3,
            strIngredient4 to strMeasure4,
            strIngredient5 to strMeasure5,
            strIngredient6 to strMeasure6,
            strIngredient7 to strMeasure7,
            strIngredient8 to strMeasure8,
            strIngredient9 to strMeasure9,
            strIngredient10 to strMeasure10
        )
        val formattedIngredients = pairs
            .filter { !it.first.isNullOrBlank() }
            .joinToString("\n") { (ing, meas) ->
                val cleanMeasure = meas?.trim().orEmpty()
                if (cleanMeasure.isNotEmpty()) "$cleanMeasure ${ing!!.trim()}" else ing!!.trim()
            }
            .ifBlank { "Ingredients fetched from TheMealDB" }

        val mappedCategory = when {
            strArea.equals("Egyptian", ignoreCase = true) -> "Egyptian"
            strCategory.equals("Breakfast", ignoreCase = true) -> "Breakfast"
            strCategory.equals("Dessert", ignoreCase = true) -> "Dessert"
            strCategory.equals("Vegetarian", ignoreCase = true) ||
                strCategory.equals("Vegan", ignoreCase = true) -> "Vegetarian"
            else -> "Dinner"
        }

        val areaLabel = strArea?.takeIf { it.isNotBlank() } ?: "International"
        val catLabel = strCategory?.takeIf { it.isNotBlank() } ?: "Dish"

        return RecipeEntity(
            title = strMeal?.trim().orEmpty().ifBlank { "Online Meal" },
            description = "$areaLabel $catLabel imported from TheMealDB Online API.",
            category = mappedCategory,
            prepTimeMinutes = 35,
            servings = 4,
            ingredients = formattedIngredients,
            instructions = strInstructions?.trim().orEmpty().ifBlank { "Follow preparation steps." },
            imageUri = strMealThumb?.trim()?.takeIf { it.isNotBlank() },
            sourceUrl = strYoutube?.trim()?.takeIf { it.isNotBlank() }
                ?: strSource?.trim()?.takeIf { it.isNotBlank() }
        )
    }
}
