package br.com.sobrouoque.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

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
 * Esqueleto da navegação. Cada composable abaixo é um PLACEHOLDER:
 * substitua pela tela real na branch do responsável (ver README).
 */
@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Routes.WELCOME) {

        // @gabrieldiferreira — feat/local-storage
        composable(Routes.WELCOME) {
            PlaceholderScreen(
                title = "Sobrou o Quê?",
                actions = listOf(
                    "Começar" to { navController.navigate(Routes.CAPTURE) },
                    "Minhas Receitas" to { navController.navigate(Routes.FAVORITES) }
                )
            )
        }

        // @Allyson1990 — feat/camera-capture
        composable(Routes.CAPTURE) {
            PlaceholderScreen(
                title = "Tire uma foto ou escolha da galeria",
                actions = listOf("Analisar Geladeira" to { navController.navigate(Routes.LOADING) })
            )
        }

        // @marinaferreiradev — feat/recipes-ui
        composable(Routes.LOADING) {
            PlaceholderScreen(
                title = "Procurando ingredientes na sua geladeira...",
                actions = listOf("(simular fim da análise)" to {
                    navController.navigate(Routes.INGREDIENTS) {
                        popUpTo(Routes.CAPTURE) // não volta para o loading
                    }
                })
            )
        }

        // @marinaferreiradev — feat/recipes-ui
        composable(Routes.INGREDIENTS) {
            PlaceholderScreen(
                title = "Ingredientes encontrados",
                actions = listOf("Gerar receitas" to { navController.navigate(Routes.RESULTS) })
            )
        }

        // @marinaferreiradev — feat/recipes-ui
        composable(Routes.RESULTS) {
            PlaceholderScreen(
                title = "Receitas para hoje",
                actions = listOf("Abrir receita #1" to { navController.navigate(Routes.detail(1)) })
            )
        }

        // @marinaferreiradev — feat/recipes-ui (inclui áudio TTS)
        composable(
            route = Routes.DETAIL_WITH_ARG,
            arguments = listOf(navArgument(Routes.ARG_RECIPE_ID) { type = NavType.IntType })
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getInt(Routes.ARG_RECIPE_ID) ?: 0
            PlaceholderScreen(
                title = "Detalhe da receita #$recipeId",
                actions = listOf("Concluir" to {
                    navController.popBackStack(Routes.WELCOME, inclusive = false)
                })
            )
        }

        // @gabrieldiferreira — feat/local-storage
        composable(Routes.FAVORITES) {
            PlaceholderScreen(
                title = "Minhas Receitas",
                actions = listOf("Voltar" to { navController.popBackStack() })
            )
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    actions: List<Pair<String, () -> Unit>>
) {
    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineMedium)
            actions.forEach { (label, onClick) ->
                Button(onClick = onClick) { Text(label) }
            }
        }
    }
}
