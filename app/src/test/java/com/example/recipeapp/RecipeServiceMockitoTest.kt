package com.example.recipeapp

import com.example.recipeapp.data.local.entity.RecipeEntity
import com.example.recipeapp.data.repository.RecipeRepository
import com.example.recipeapp.domain.RecipeManagerService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

/**
 * Isolated unit tests using JUnit 4 + Mockito (@Mock, @InjectMocks, when/thenReturn, verify)
 * to test [RecipeManagerService] without touching the real Room SQLite database.
 */
class RecipeServiceMockitoTest {

    @Mock
    private lateinit var mockRepository: RecipeRepository

    @InjectMocks
    private lateinit var recipeService: RecipeManagerService

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
    }

    @Test
    fun addValidatedRecipe_validRecipe_callsInsertAndReturnsTrue() = runTest {
        val validRecipe = RecipeEntity(
            id = 0,
            title = "Grilled Kofta",
            description = "Charcoal grilled beef kofta",
            category = "Egyptian",
            prepTimeMinutes = 35,
            servings = 4,
            ingredients = "Minced beef, Onion, Parsley, Spices",
            instructions = "Shape onto skewers and grill."
        )

        `when`(mockRepository.insertRecipe(validRecipe)).thenReturn(10L)

        val accepted = recipeService.addValidatedRecipe(validRecipe)

        assertTrue(accepted)
        verify(mockRepository).insertRecipe(validRecipe)
    }

    @Test
    fun addValidatedRecipe_emptyTitle_returnsFalseAndNeverCallsRepository() = runTest {
        val invalidRecipe = RecipeEntity(
            id = 0,
            title = "",
            description = "Invalid empty title",
            category = "Egyptian",
            prepTimeMinutes = 20,
            servings = 2,
            ingredients = "Salt",
            instructions = "None"
        )

        val accepted = recipeService.addValidatedRecipe(invalidRecipe)

        assertFalse(accepted)
        verify(mockRepository, never()).insertRecipe(invalidRecipe)
    }

    @Test
    fun toggleRecipeFavorite_validId_verifiesInvertedFavoriteCall() = runTest {
        recipeService.toggleRecipeFavorite(recipeId = 7, currentlyFavorite = false)

        verify(mockRepository).toggleFavorite(7, true)
    }

    @Test
    fun removeRecipe_savedEntity_callsDeleteOnRepository() = runTest {
        val existingRecipe = RecipeEntity(
            id = 5,
            title = "Umm Ali",
            description = "Egyptian bread pudding dessert",
            category = "Dessert",
            prepTimeMinutes = 25,
            servings = 6,
            ingredients = "Puff pastry, Milk, Nuts",
            instructions = "Bake until golden brown."
        )

        val deleted = recipeService.removeRecipe(existingRecipe)

        assertTrue(deleted)
        verify(mockRepository).deleteRecipe(existingRecipe)
    }

    @Test
    fun buildQuickSummary_formatsTitleCategoryAndTime() {
        val recipe = RecipeEntity(
            id = 3,
            title = "Ful Medames",
            description = "Classic breakfast",
            category = "Breakfast",
            prepTimeMinutes = 15,
            servings = 2,
            ingredients = "Fava beans, Olive oil, Lemon",
            instructions = "Warm and season."
        )

        assertEquals("Ful Medames (Breakfast) - 15 mins", recipeService.buildQuickSummary(recipe))
    }
}
