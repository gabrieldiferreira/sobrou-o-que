package br.com.sobrouoque.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.sobrouoque.domain.Recipe
import br.com.sobrouoque.ui.components.RecipeImagePlaceholder
import br.com.sobrouoque.ui.components.SobrouScaffold
import br.com.sobrouoque.ui.theme.SobrouOQueTheme

/**
 * Tela 7 — favorites
 * Responsável: @gabrieldiferreira (feat/local-storage)
 * Prancha: docs/telas/07-favorites.png
 *
 * HOJE: mostra as receitas de exemplo marcadas como favoritas.
 * TODO: val favorites by repository.observeFavorites().collectAsState(initial = emptyList())
 */
@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onRecipeClick: (Recipe) -> Unit,
    initialFavorites: List<Recipe> = SampleData.recipes.filter { it.isFavorite }
) {
    val favorites = remember { initialFavorites.toMutableStateList() }

    SobrouScaffold(title = "Minhas Receitas", onBack = onBack) {
        Spacer(Modifier.height(20.dp))

        // [2] Título
        Text("Receitas salvas", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)

        Spacer(Modifier.height(16.dp))

        if (favorites.isEmpty()) {
            // [6] Estado vazio
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Filled.FavoriteBorder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Nenhuma receita salva ainda.\nToque no ❤️ de uma receita para guardar aqui.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            // [3] Lista
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(favorites, key = { it.id }) { recipe ->
                    // [4] Card compacto
                    Card(
                        onClick = { onRecipeClick(recipe) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            ) {
                                RecipeImagePlaceholder(Modifier.fillMaxSize())
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(recipe.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${recipe.prepTimeMinutes} min",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            // [5] Remover dos favoritos
                            IconButton(onClick = { favorites.remove(recipe) /* TODO: removeFavorite no Room */ }) {
                                Icon(Icons.Filled.Favorite, contentDescription = "Remover dos favoritos", tint = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun FavoritesScreenPreview() {
    SobrouOQueTheme { FavoritesScreen(onBack = {}, onRecipeClick = {}) }
}
