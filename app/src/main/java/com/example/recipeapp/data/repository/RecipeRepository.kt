package com.example.recipeapp.data.repository

import com.example.recipeapp.data.local.dao.RecipeDao
import com.example.recipeapp.data.local.database.SampleData
import com.example.recipeapp.data.local.entity.RecipeEntity
import com.example.recipeapp.data.remote.MealApiService
import com.example.recipeapp.data.remote.MealRetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Interface defining local Room + remote TheMealDB recipe data operations.
 */
interface RecipeRepository {
    fun getAllRecipes(): Flow<List<RecipeEntity>>
    fun getFavoriteRecipes(): Flow<List<RecipeEntity>>
    fun getRecipesByCategory(category: String): Flow<List<RecipeEntity>>
    fun searchRecipes(query: String): Flow<List<RecipeEntity>>
    fun getRecipeById(id: Int): Flow<RecipeEntity?>
    suspend fun insertRecipe(recipe: RecipeEntity): Long
    suspend fun updateRecipe(recipe: RecipeEntity)
    suspend fun deleteRecipe(recipe: RecipeEntity)
    suspend fun toggleFavorite(recipeId: Int, isFavorite: Boolean)
    suspend fun ensureSampleDataPopulated()
    suspend fun fetchAndSaveOnlineMeals(query: String): Int
    suspend fun fetchAndSaveRandomOnlineMeal(): RecipeEntity?
}

/**
 * Concrete implementation of [RecipeRepository] combining Room [RecipeDao] and [MealApiService].
 */
class RecipeRepositoryImpl(
    private val recipeDao: RecipeDao,
    private val mealApiService: MealApiService = MealRetrofitClient.api
) : RecipeRepository {

    override fun getAllRecipes(): Flow<List<RecipeEntity>> = recipeDao.getAllRecipes()

    override fun getFavoriteRecipes(): Flow<List<RecipeEntity>> = recipeDao.getFavoriteRecipes()

    override fun getRecipesByCategory(category: String): Flow<List<RecipeEntity>> =
        recipeDao.getRecipesByCategory(category)

    override fun searchRecipes(query: String): Flow<List<RecipeEntity>> =
        recipeDao.searchRecipes(query)

    override fun getRecipeById(id: Int): Flow<RecipeEntity?> = recipeDao.getRecipeById(id)

    override suspend fun insertRecipe(recipe: RecipeEntity): Long = recipeDao.insertRecipe(recipe)

    override suspend fun updateRecipe(recipe: RecipeEntity) = recipeDao.updateRecipe(recipe)

    override suspend fun deleteRecipe(recipe: RecipeEntity) = recipeDao.deleteRecipe(recipe)

    override suspend fun toggleFavorite(recipeId: Int, isFavorite: Boolean) =
        recipeDao.updateFavoriteStatus(recipeId, isFavorite)

    override suspend fun ensureSampleDataPopulated() {
        if (recipeDao.getRecipeCount() == 0) {
            recipeDao.insertAll(SampleData.initialRecipes)
        } else {
            // Backfill real food photos for any existing rows upgraded from Phase 1
            val sampleById = SampleData.initialRecipes.associateBy { it.id }
            val current = recipeDao.getAllRecipes().first()
            current.forEach { existing ->
                if (existing.imageUri.isNullOrBlank()) {
                    val sample = sampleById[existing.id]
                    if (sample != null && !sample.imageUri.isNullOrBlank()) {
                        recipeDao.updateRecipe(
                            existing.copy(
                                title = sample.title,
                                description = sample.description,
                                imageUri = sample.imageUri
                            )
                        )
                    }
                }
            }
        }
    }

    override suspend fun fetchAndSaveOnlineMeals(query: String): Int {
        val cleanQuery = query.trim()
        if (cleanQuery.isBlank()) return 0
        return try {
            val response = mealApiService.searchMeals(cleanQuery)
            val remoteMeals = response.meals.orEmpty()
            if (remoteMeals.isEmpty()) return 0

            val existingTitles = recipeDao.getAllRecipes().first()
                .map { it.title.lowercase() }
                .toSet()

            var addedCount = 0
            remoteMeals.take(6).forEach { dto ->
                val entity = dto.toRecipeEntity()
                if (entity.title.lowercase() !in existingTitles) {
                    recipeDao.insertRecipe(entity)
                    addedCount++
                }
            }
            addedCount
        } catch (e: Exception) {
            0
        }
    }

    override suspend fun fetchAndSaveRandomOnlineMeal(): RecipeEntity? {
        return try {
            val dto = mealApiService.getRandomMeal().meals?.firstOrNull() ?: return null
            val entity = dto.toRecipeEntity()
            val newId = recipeDao.insertRecipe(entity).toInt()
            entity.copy(id = newId)
        } catch (e: Exception) {
            null
        }
    }
}
