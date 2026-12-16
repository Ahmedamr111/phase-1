package com.example.recipeapp

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.RestaurantMenu
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.recipeapp.ui.components.ConfirmDeleteDialog
import com.example.recipeapp.ui.components.EmptyStateView
import com.example.recipeapp.ui.theme.RecipeAppTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented Android & Espresso/Compose UI tests verifying app context and UI components.
 */
@RunWith(AndroidJUnit4::class)
class RecipeAppInstrumentedTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun useAppContext_matchesPackageName() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.recipeapp", appContext.packageName)
    }

    @Test
    fun emptyStateView_displaysTitleAndSubtitle() {
        composeTestRule.setContent {
            RecipeAppTheme {
                EmptyStateView(
                    icon = Icons.Outlined.RestaurantMenu,
                    title = "No Favorite Recipes Yet",
                    message = "Tap the heart icon on any recipe to save it here."
                )
            }
        }

        composeTestRule.onNodeWithText("No Favorite Recipes Yet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tap the heart icon on any recipe to save it here.")
            .assertIsDisplayed()
    }

    @Test
    fun confirmDeleteDialog_triggersConfirmCallbackOnDeleteClick() {
        var confirmed = false

        composeTestRule.setContent {
            RecipeAppTheme {
                ConfirmDeleteDialog(
                    recipeTitle = "Koshary",
                    onConfirm = { confirmed = true },
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Delete").performClick()
        assertTrue(confirmed)
    }
}
