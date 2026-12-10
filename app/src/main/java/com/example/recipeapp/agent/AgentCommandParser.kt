package com.example.recipeapp.agent

/**
 * Represents an agentic control command emitted by the LLM after the "||" delimiter.
 */
sealed class AgentCommand {
    data object None : AgentCommand()
    data class ChangeTheme(val mode: String) : AgentCommand()
    data class Navigate(val screen: String) : AgentCommand()
    data class SearchRecipes(val query: String) : AgentCommand()
    data class ToggleFavorite(val recipeTitle: String) : AgentCommand()
    data class ImportOnlineMeal(val query: String) : AgentCommand()
    data class AddRecipe(
        val title: String,
        val category: String,
        val prepTimeMinutes: Int,
        val servings: Int,
        val ingredients: String,
        val instructions: String
    ) : AgentCommand()
}

/**
 * Holds the clean reply shown to the user and the parsed [AgentCommand] to execute.
 */
data class ParsedAgentResponse(
    val userReply: String,
    val command: AgentCommand
)

/**
 * Parses LLM responses that follow the "Reply||KEY=VALUE" control format.
 */
object AgentCommandParser {

    fun parse(rawResponse: String): ParsedAgentResponse {
        val trimmed = rawResponse.trim()
        if (!trimmed.contains("||")) {
            return ParsedAgentResponse(userReply = trimmed, command = AgentCommand.None)
        }

        val parts = trimmed.split("||", limit = 2)
        val visibleReply = parts[0].trim().ifEmpty { "Done!" }
        val commandPart = parts.getOrNull(1)?.trim().orEmpty()

        if (!commandPart.contains("=")) {
            return ParsedAgentResponse(userReply = visibleReply, command = AgentCommand.None)
        }

        val cmdPieces = commandPart.split("=", limit = 2)
        val actionKey = cmdPieces[0].trim().uppercase()
        val actionValue = cmdPieces[1].trim()

        val parsedCommand = when (actionKey) {
            "THEME", "COLOR" -> {
                if (actionValue.isBlank()) AgentCommand.None
                else AgentCommand.ChangeTheme(actionValue.uppercase())
            }
            "NAVIGATE", "OPEN" -> {
                if (actionValue.isBlank()) AgentCommand.None
                else AgentCommand.Navigate(actionValue.uppercase())
            }
            "SEARCH" -> {
                if (actionValue.isBlank()) AgentCommand.None
                else AgentCommand.SearchRecipes(actionValue)
            }
            "FAVORITE" -> {
                if (actionValue.isBlank()) AgentCommand.None
                else AgentCommand.ToggleFavorite(actionValue)
            }
            "IMPORT_ONLINE" -> {
                if (actionValue.isBlank()) AgentCommand.None
                else AgentCommand.ImportOnlineMeal(actionValue)
            }
            "ADD_RECIPE" -> parseAddRecipePayload(actionValue)
            else -> AgentCommand.None
        }

        return ParsedAgentResponse(userReply = visibleReply, command = parsedCommand)
    }

    private fun parseAddRecipePayload(payload: String): AgentCommand {
        val fields = payload.split(";").map { it.trim() }
        if (fields.isEmpty() || fields[0].isBlank()) {
            return AgentCommand.None
        }
        val title = fields[0]
        val category = fields.getOrNull(1)?.ifBlank { "Quick & Easy" } ?: "Quick & Easy"
        val prepMinutes = fields.getOrNull(2)?.toIntOrNull()?.takeIf { it > 0 } ?: 20
        val servings = fields.getOrNull(3)?.toIntOrNull()?.takeIf { it > 0 } ?: 2
        val ingredients = fields.getOrNull(4)?.ifBlank { "Basic pantry ingredients" }
            ?: "Basic pantry ingredients"
        val instructions = fields.getOrNull(5)?.ifBlank { "Mix ingredients and cook until ready." }
            ?: "Mix ingredients and cook until ready."

        return AgentCommand.AddRecipe(
            title = title,
            category = category,
            prepTimeMinutes = prepMinutes,
            servings = servings,
            ingredients = ingredients,
            instructions = instructions
        )
    }
}
