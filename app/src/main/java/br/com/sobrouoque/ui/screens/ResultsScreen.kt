package br.com.sobrouoque.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.sobrouoque.domain.Recipe
import br.com.sobrouoque.ui.components.RecipeImagePlaceholder
import br.com.sobrouoque.ui.components.SobrouScaffold
import br.com.sobrouoque.ui.theme.SobrouOQueTheme

/**
 * Tela 5 — results
 * Responsável: @marinaferreiradev (feat/recipes-ui)
 * Prancha: docs/telas/05-results.png
 *
 * HOJE: usa SampleData.recipes e o ❤️ só muda na tela.
 * TODO: receber as receitas da IA (@Lira95) e salvar o ❤️ no Room (@gabrieldiferreira).
 */
@Composable
fun ResultsScreen(
    onBack: () -> Unit,
    onRecipeClick: (Recipe) -> Unit,
    initialRecipes: List<Recipe> = SampleData.recipes
) {
    val recipes = remember { initialRecipes.toMutableStateList() }

    SobrouScaffold(title = "Sobrou o Quê?", onBack = onBack) {
        Spacer(Modifier.height(20.dp))

        // [2] Título
        Text(
            "Receitas para hoje",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(16.dp))

        // [3] Lista
        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(recipes, key = { it.id }) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    onClick = { onRecipeClick(recipe) },
                    onFavoriteChange = { fav ->
                        val i = recipes.indexOf(recipe)
                        if (i >= 0) recipes[i] = recipe.copy(isFavorite = fav)
                        // TODO: RecipeHistoryRepository.saveFavorite / removeFavorite
                    }
                )
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

/** [4] Card de receita — reaproveitável na tela de favoritos. */
@Composable
fun RecipeCard(
    recipe: Recipe,
    onClick: () -> Unit,
    onFavoriteChange: (Boolean) -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box {
            // [5] Imagem
            RecipeImagePlaceholder(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            )
            // [6] Favoritar
            IconToggleButton(
                checked = recipe.isFavorite,
                onCheckedChange = onFavoriteChange,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            ) {
                Icon(
                    imageVector = if (recipe.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                    contentDescription = "Favoritar",
                    tint = if (recipe.isFavorite) MaterialTheme.colorScheme.secondary else Color.White
                )
            }
        }
        // [7] Título e tempo
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Text(recipe.title, style = MaterialTheme.typography.titleMedium)
            Text(
                "${recipe.prepTimeMinutes} min",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun ResultsScreenPreview() {
    SobrouOQueTheme { ResultsScreen(onBack = {}, onRecipeClick = {}) }
}
