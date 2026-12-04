package br.com.sobrouoque.ui.navigation

import androidx.compose.runtime.Composable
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
import br.com.sobrouoque.ui.screens.SampleData
import br.com.sobrouoque.ui.screens.WelcomeScreen

/** Rotas do app. Fluxo: welcome -> capture -> loading -> ingredients -> results -> detail. */
object Routes {
    const val WELCOME = "welcome"
    const val CAPTURE = "capture"
    const val LOADING = "loading"
    const val INGREDIENTS = "ingredients"
    const val RESULTS = "results"
    const val DETAIL = "detail"
    const val FAVORITES = "favorites"

    const val ARG_RECIPE_ID = "recipeId"
    const val DETAIL_WITH_ARG = "$DETAIL/{$ARG_RECIPE_ID}"
    fun detail(recipeId: Int) = "$DETAIL/$recipeId"
}

/**
 * Navegação do app. As telas já têm o visual pronto (ui/screens) e usam dados de
 * exemplo (SampleData). Cada integrante troca os dados falsos pelos reais na sua branch.
 */
@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.WELCOME) {

        composable(Routes.WELCOME) {
            WelcomeScreen(
                onStartClick = { navController.navigate(Routes.CAPTURE) },
                onMyRecipesClick = { navController.navigate(Routes.FAVORITES) }
            )
        }

        composable(Routes.CAPTURE) {
            CaptureScreen(
                onBack = { navController.popBackStack() },
                onAnalyzeClick = { navController.navigate(Routes.LOADING) }
            )
        }

        composable(Routes.LOADING) {
            LoadingScreen(
                onFinished = {
                    navController.navigate(Routes.INGREDIENTS) {
                        popUpTo(Routes.LOADING) { inclusive = true } // não volta para o loading
                    }
                }
            )
        }

        composable(Routes.INGREDIENTS) {
            IngredientsScreen(
                onBack = { navController.popBackStack() },
                onGenerateClick = { _ ->
                    // TODO (@Lira95): gerar receitas com os ingredientes selecionados
                    navController.navigate(Routes.RESULTS)
                }
            )
        }

        composable(Routes.RESULTS) {
            ResultsScreen(
                onBack = { navController.popBackStack() },
                onRecipeClick = { recipe -> navController.navigate(Routes.detail(recipe.id)) }
            )
        }

        composable(
            route = Routes.DETAIL_WITH_ARG,
            arguments = listOf(navArgument(Routes.ARG_RECIPE_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getInt(Routes.ARG_RECIPE_ID) ?: 0
            DetailScreen(
                recipe = SampleData.recipeById(recipeId), // TODO: buscar a receita real
                onBack = { navController.popBackStack() },
                onFinishClick = { navController.popBackStack(Routes.WELCOME, inclusive = false) }
            )
        }

        composable(Routes.FAVORITES) {
            FavoritesScreen(
                onBack = { navController.popBackStack() },
                onRecipeClick = { recipe -> navController.navigate(Routes.detail(recipe.id)) }
            )
        }
    }
}
