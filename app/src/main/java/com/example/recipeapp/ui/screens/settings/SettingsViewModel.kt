package com.example.recipeapp.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeapp.agent.GeminiAgentService
import com.example.recipeapp.data.datastore.AppThemeMode
import com.example.recipeapp.data.datastore.UserPreferencesRepository
import com.example.recipeapp.data.local.entity.RecipeEntity
import com.example.recipeapp.data.repository.RecipeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: UserPreferencesRepository,
    private val recipeRepository: RecipeRepository,
    private val geminiAgentService: GeminiAgentService? = null
) : ViewModel() {

    val themeMode: StateFlow<AppThemeMode> = preferencesRepository.themeModeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppThemeMode.SYSTEM
        )

    val recipes: StateFlow<List<RecipeEntity>> = recipeRepository.getAllRecipes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _apiKey = MutableStateFlow(geminiAgentService?.getApiKey().orEmpty())
    val apiKey: StateFlow<String> = _apiKey.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun updateApiKey(newKey: String) {
        _apiKey.value = newKey
        geminiAgentService?.saveApiKey(newKey)
    }
}
