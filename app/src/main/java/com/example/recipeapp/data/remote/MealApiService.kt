package com.example.recipeapp.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit REST interface for TheMealDB public recipes API (no API key required).
 */
interface MealApiService {

    @GET("search.php")
    suspend fun searchMeals(@Query("s") query: String): MealResponse

    @GET("random.php")
    suspend fun getRandomMeal(): MealResponse

    @GET("lookup.php")
    suspend fun getMealById(@Query("i") id: String): MealResponse

    @GET("filter.php")
    suspend fun getMealsByCategory(@Query("c") category: String): MealResponse
}
