package br.com.sobrouoque.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import br.com.sobrouoque.ui.screens.CaptureScreen
import br.com.sobrouoque.ui.screens.DetailScreen
import br.com.sobrouoque.ui.screens.FavoritesScreen
import br.com.sobrouoque.ui.screens.IngredientsScreen
import br.com.sobrouoque.ui.screens.LoadingScreen
import br.com.sobrouoque.ui.screens.ResultsScreen
import br.com.sobrouoque.ui.screens.WelcomeScreen

private object Routes {
    const val WELCOME = "welcome"
    const val CAPTURE = "capture"
    const val ANALYZING = "loading/photo"
    const val GENERATING = "loading/recipes"
    const val INGREDIENTS = "ingredients"
    const val RESULTS = "results"
    const val FAVORITES = "favorites"
    const val DETAIL = "detail/{recipeId}?saved={saved}"

    fun detail(recipeId: Int, saved: Boolean = false) = "detail/$recipeId?saved=$saved"
}

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController(),
    pantry: PantryViewModel = viewModel()
) {
    val favorites by pantry.favorites.collectAsState()
    val goBack: () -> Unit = { navController.popBackStack() }

    NavHost(navController = navController, startDestination = Routes.WELCOME) {
        composable(Routes.WELCOME) {
            WelcomeScreen(
                onStartClick = {
                    pantry.start()
                    navController.navigate(Routes.CAPTURE)
                },
                onMyRecipesClick = { navController.navigate(Routes.FAVORITES) }
            )
        }

        composable(Routes.CAPTURE) {
            CaptureScreen(
                photo = pantry.photo,
                onBack = goBack,
                onPhotoSelected = { pantry.photo = it },
                onAnalyzeClick = { navController.navigate(Routes.ANALYZING) },
                onExampleClick = {
                    pantry.useExample()
                    navController.navigate(Routes.INGREDIENTS)
                }
            )
        }

        composable(Routes.ANALYZING) {
            LoadingScreen(
                message = "Procurando ingredientes na sua geladeira...",
                errorMessage = "Não foi possível analisar a foto. Confira a conexão e a chave do Gemini.",
                load = pantry::identifyIngredients,
                onFinished = {
                    if (navController.currentDestination?.route == Routes.ANALYZING) {
                        pantry.ingredients = it
                        navController.navigate(Routes.INGREDIENTS) {
                            popUpTo(Routes.ANALYZING) { inclusive = true }
                        }
                    }
                },
                onBack = goBack
            )
        }

        composable(Routes.INGREDIENTS) {
            IngredientsScreen(
                ingredients = pantry.ingredients,
                isDemo = pantry.isDemo,
                onBack = goBack,
                onIngredientsChange = { pantry.ingredients = it },
                onGenerateClick = { navController.navigate(Routes.GENERATING) }
            )
        }

        composable(Routes.GENERATING) {
            LoadingScreen(
                message = "Pensando em receitas rápidas...",
                errorMessage = "Não foi possível gerar receitas. Confira a conexão e tente novamente.",
                load = pantry::suggestRecipes,
                onFinished = {
                    if (navController.currentDestination?.route == Routes.GENERATING) {
                        pantry.recipes = it
                        navController.navigate(Routes.RESULTS) {
                            popUpTo(Routes.GENERATING) { inclusive = true }
                        }
                    }
                },
                onBack = goBack
            )
        }

        composable(Routes.RESULTS) {
            ResultsScreen(
                recipes = pantry.recipes.map { recipe ->
                    recipe.copy(isFavorite = pantry.matchingFavorite(recipe, favorites) != null)
                },
                isDemo = pantry.isDemo,
                onBack = goBack,
                onRecipeClick = { navController.navigate(Routes.detail(it.id)) },
                onFavoriteChange = pantry::setFavorite
            )
        }

        composable(
            Routes.DETAIL,
            arguments = listOf(
                navArgument("recipeId") { type = NavType.IntType },
                navArgument("saved") {
                    type = NavType.BoolType
                    defaultValue = false
                }
            )
        ) { entry ->
            val id = entry.arguments?.getInt("recipeId")
            val saved = entry.arguments?.getBoolean("saved") == true
            // A rota separa os IDs da busca atual dos IDs gerados pelo Room.
            val recipe = if (saved && id != null) {
                var opened by remember(id) { mutableStateOf(favorites.find { it.id == id }) }
                LaunchedEffect(id) {
                    if (opened == null) opened = pantry.getSavedRecipe(id)
                }
                opened
            } else {
                pantry.recipes.find { it.id == id }
            }
            DetailScreen(
                recipe = recipe?.copy(isFavorite = pantry.matchingFavorite(recipe, favorites) != null),
                onBack = goBack,
                onFavoriteChange = { favorite -> recipe?.let { pantry.setFavorite(it, favorite) } },
                onFinishClick = { navController.popBackStack(Routes.WELCOME, inclusive = false) }
            )
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                favorites = favorites,
                onBack = goBack,
                onRecipeClick = { navController.navigate(Routes.detail(it.id, saved = true)) },
                onRemoveFavorite = { pantry.setFavorite(it, false) }
            )
        }
    }
}
