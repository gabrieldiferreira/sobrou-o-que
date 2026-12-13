package br.com.sobrouoque.ui.navigation

import android.app.Application
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import br.com.sobrouoque.data.GeminiPantryAiRepository
import br.com.sobrouoque.data.RoomRecipeHistoryRepository
import br.com.sobrouoque.domain.Ingredient
import br.com.sobrouoque.domain.PantryAiRepository
import br.com.sobrouoque.domain.Recipe
import br.com.sobrouoque.domain.RecipeHistoryRepository
import br.com.sobrouoque.ui.screens.SampleData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PantryViewModel(application: Application) : AndroidViewModel(application) {
    private val pantry: PantryAiRepository = GeminiPantryAiRepository()
    private val history: RecipeHistoryRepository = RoomRecipeHistoryRepository.getInstance(application)

    var photo by mutableStateOf<Bitmap?>(null)
    var ingredients by mutableStateOf(emptyList<Ingredient>())
    var recipes by mutableStateOf(emptyList<Recipe>())
    var isDemo by mutableStateOf(false)
        private set

    val favorites = history.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun start() {
        photo = null
        ingredients = emptyList()
        recipes = emptyList()
        isDemo = false
    }

    fun useExample() {
        isDemo = true
        ingredients = SampleData.ingredients
        recipes = emptyList()
    }

    suspend fun identifyIngredients(): Result<List<Ingredient>> {
        val image = photo
            ?: return Result.failure(IllegalStateException("Escolha uma foto para analisar."))
        return pantry.identifyIngredients(image).onSuccess { isDemo = false }
    }

    suspend fun suggestRecipes(): Result<List<Recipe>> =
        if (isDemo) Result.success(SampleData.recipesFor(ingredients))
        else pantry.suggestRecipes(ingredients)

    suspend fun getSavedRecipe(id: Int): Recipe? = history.getRecipeById(id)

    fun matchingFavorite(recipe: Recipe, savedRecipes: List<Recipe> = favorites.value): Recipe? =
        savedRecipes.firstOrNull {
            it.title == recipe.title && it.prepTimeMinutes == recipe.prepTimeMinutes &&
                it.ingredients == recipe.ingredients && it.instructions == recipe.instructions
        }

    fun setFavorite(recipe: Recipe, favorite: Boolean) {
        viewModelScope.launch {
            try {
                if (favorite) {
                    history.saveFavorite(recipe)
                } else {
                    matchingFavorite(recipe)?.let { history.removeFavorite(it) }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                Toast.makeText(
                    getApplication<Application>(),
                    "Não foi possível atualizar os favoritos.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
