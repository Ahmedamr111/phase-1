package com.example.recipeapp.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeapp.data.local.entity.RecipeEntity
import com.example.recipeapp.data.repository.RecipeRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModel(
    private val repository: RecipeRepository,
    initialQuery: String = ""
) : ViewModel() {

    val searchQuery = MutableStateFlow(initialQuery)

    private val _isSearchingOnline = MutableStateFlow(false)
    val isSearchingOnline: StateFlow<Boolean> = _isSearchingOnline.asStateFlow()

    val searchResults: StateFlow<List<RecipeEntity>> = searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.getAllRecipes()
            } else {
                repository.searchRecipes(query.trim())
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onSearchQueryChanged(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun clearQuery() {
        searchQuery.value = ""
    }

    fun toggleFavorite(recipe: RecipeEntity) {
        viewModelScope.launch {
            repository.toggleFavorite(recipe.id, !recipe.isFavorite)
        }
    }

    fun searchOnlineFromMealDb(onCompleted: (String) -> Unit) {
        val currentQuery = searchQuery.value.trim()
        if (currentQuery.isBlank() || _isSearchingOnline.value) return
        viewModelScope.launch {
            _isSearchingOnline.value = true
            val count = repository.fetchAndSaveOnlineMeals(currentQuery)
            _isSearchingOnline.value = false
            if (count > 0) {
                onCompleted("Imported $count online recipe(s) for '$currentQuery' from TheMealDB!")
            } else {
                onCompleted("No new online meals found for '$currentQuery'.")
            }
        }
    }
}
