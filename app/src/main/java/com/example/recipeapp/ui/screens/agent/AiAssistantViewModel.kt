package com.example.recipeapp.ui.screens.agent

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeapp.agent.AgentActionExecutor
import com.example.recipeapp.agent.AgentCommandParser
import com.example.recipeapp.agent.GeminiAgentService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChatMessageUi(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val executedActionBadge: String? = null
)

data class AiAssistantUiState(
    val messages: List<ChatMessageUi> = emptyList(),
    val inputText: String = "",
    val isLoading: Boolean = false,
    val hasApiKey: Boolean = false
)

class AiAssistantViewModel(
    private val geminiService: GeminiAgentService,
    private val actionExecutor: AgentActionExecutor
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    init {
        loadSavedHistory()
    }

    fun refreshApiKeyStatus() {
        _uiState.update { it.copy(hasApiKey = geminiService.getApiKey().isNotBlank()) }
    }

    private fun loadSavedHistory() {
        val jsonArray = geminiService.getChatHistoryJson()
        val loaded = mutableListOf<ChatMessageUi>()

        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.optJSONObject(i) ?: continue
            val role = obj.optString("role")
            val content = obj.optString("content")
            if (role == "user") {
                loaded.add(ChatMessageUi(isUser = true, text = content))
            } else if (role == "assistant") {
                val parsed = AgentCommandParser.parse(content)
                loaded.add(ChatMessageUi(isUser = false, text = parsed.userReply))
            }
        }

        if (loaded.isEmpty()) {
            loaded.add(
                ChatMessageUi(
                    isUser = false,
                    text = "Hi! I am your Agentic AI Chef. Ask me for cooking ideas, or tell me to change the theme, add a new recipe, mark a favorite, or search recipes!"
                )
            )
        }

        _uiState.update {
            it.copy(
                messages = loaded,
                hasApiKey = geminiService.getApiKey().isNotBlank()
            )
        }
    }

    fun onInputChanged(newValue: String) {
        _uiState.update { it.copy(inputText = newValue) }
    }

    fun saveApiKey(key: String) {
        geminiService.saveApiKey(key)
        refreshApiKeyStatus()
    }

    fun clearConversation() {
        geminiService.clearHistory()
        _uiState.update {
            it.copy(
                messages = listOf(
                    ChatMessageUi(
                        isUser = false,
                        text = "Chat history cleared! How can I control the app or help you cook today?"
                    )
                )
            )
        }
    }

    fun sendPrompt(
        overridePrompt: String? = null,
        onNavigate: (String) -> Unit
    ) {
        val prompt = (overridePrompt ?: _uiState.value.inputText).trim()
        if (prompt.isBlank() || _uiState.value.isLoading) return

        val userMsg = ChatMessageUi(isUser = true, text = prompt)
        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                inputText = if (overridePrompt == null) "" else it.inputText,
                isLoading = true
            )
        }

        geminiService.getResponse(prompt) { rawReply ->
            viewModelScope.launch {
                val parsed = AgentCommandParser.parse(rawReply)
                val badge = actionExecutor.execute(parsed.command, onNavigate)
                val botMsg = ChatMessageUi(
                    isUser = false,
                    text = parsed.userReply,
                    executedActionBadge = badge
                )
                _uiState.update {
                    it.copy(
                        messages = it.messages + botMsg,
                        isLoading = false
                    )
                }
            }
        }
    }
}
