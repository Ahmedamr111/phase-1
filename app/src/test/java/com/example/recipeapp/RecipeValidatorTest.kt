package com.example.recipeapp

import com.example.recipeapp.agent.AgentCommand
import com.example.recipeapp.agent.AgentCommandParser
import com.example.recipeapp.data.local.entity.RecipeEntity
import com.example.recipeapp.domain.RecipeValidator
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Pure JUnit 4 unit tests covering [RecipeValidator], [RecipeEntity], and [AgentCommandParser].
 */
class RecipeValidatorTest {

    private lateinit var sampleRecipe: RecipeEntity

    @Before
    fun setUp() {
        sampleRecipe = RecipeEntity(
            id = 1,
            title = "Egyptian Koshary",
            description = "Traditional street food dish",
            category = "Egyptian",
            prepTimeMinutes = 45,
            servings = 4,
            ingredients = "Rice\nLentils\nPasta\nTomato Sauce",
            instructions = "Cook ingredients and layer with crispy onions."
        )
    }

    @After
    fun tearDown() {
        // Clean up test state after each test method
    }

    @Test
    fun recipeEntity_properties_areCorrect() {
        assertEquals(1, sampleRecipe.id)
        assertEquals("Egyptian Koshary", sampleRecipe.title)
        assertEquals("Egyptian", sampleRecipe.category)
        assertFalse(sampleRecipe.isFavorite)
        assertNotNull(sampleRecipe.instructions)
    }

    @Test
    fun validateRecipeInput_withValidFields_returnsTrue() {
        val result = RecipeValidator.validateRecipeInput(
            title = "Molokhia",
            prepTimeText = "30",
            servingsText = "4"
        )
        assertTrue(result)
    }

    @Test
    fun validateRecipeInput_withEmptyTitle_returnsFalse() {
        val result = RecipeValidator.validateRecipeInput(
            title = " ",
            prepTimeText = "30",
            servingsText = "4"
        )
        assertFalse(result)
    }

    @Test
    fun validateRecipeInput_withNegativeOrInvalidPrepTime_returnsFalse() {
        assertFalse(RecipeValidator.isValidPrepTime("-10"))
        assertFalse(RecipeValidator.isValidPrepTime("0"))
        assertFalse(RecipeValidator.isValidPrepTime("abc"))
    }

    @Test
    fun scaleIngredientAmount_doublesCorrectlyForDoubleServings() {
        val scaled = RecipeValidator.scaleIngredientAmount(
            baseAmount = 200,
            baseServings = 2,
            targetServings = 4
        )
        assertEquals(400, scaled)
        assertNotEquals(200, scaled)
    }

    @Test
    fun agentCommandParser_parsesDarkThemeCommandAndHidesRawCommand() {
        val parsed = AgentCommandParser.parse("Switching to dark mode now!||THEME=DARK")
        assertEquals("Switching to dark mode now!", parsed.userReply)
        assertEquals(AgentCommand.ChangeTheme("DARK"), parsed.command)
    }

    @Test
    fun agentCommandParser_parsesAddRecipeCommandFields() {
        val raw = "Added pancakes!||ADD_RECIPE=Pancakes;Breakfast;15;2;Eggs, Milk, Flour;Mix and cook"
        val parsed = AgentCommandParser.parse(raw)

        assertEquals("Added pancakes!", parsed.userReply)
        assertTrue(parsed.command is AgentCommand.AddRecipe)
        val cmd = parsed.command as AgentCommand.AddRecipe
        assertEquals("Pancakes", cmd.title)
        assertEquals("Breakfast", cmd.category)
        assertEquals(15, cmd.prepTimeMinutes)
        assertEquals(2, cmd.servings)
    }

    @Test
    fun agentCommandParser_plainReplyWithoutDelimiter_returnsNoneCommand() {
        val parsed = AgentCommandParser.parse("Boil pasta for 8 minutes in salted water.")
        assertEquals("Boil pasta for 8 minutes in salted water.", parsed.userReply)
        assertEquals(AgentCommand.None, parsed.command)
    }
}
