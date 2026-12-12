package br.com.sobrouoque.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.sobrouoque.domain.Ingredient
import br.com.sobrouoque.ui.components.SobrouScaffold
import br.com.sobrouoque.ui.theme.SobrouOQueTheme

/**
 * Tela 4 — ingredients
 * Responsável: @marinaferreiradev (feat/recipes-ui)
 * Prancha: docs/telas/04-ingredients.png
 *
 * HOJE: usa SampleData.ingredients.
 * TODO: receber a lista que veio da IA (@Lira95) e mandar os selecionados para gerar receitas.
 */
@Composable
fun IngredientsScreen(
    onBack: () -> Unit,
    onGenerateClick: (List<Ingredient>) -> Unit,
    initialIngredients: List<Ingredient> = SampleData.ingredients
) {
    val ingredients = remember { initialIngredients.toMutableStateList() }
    var newIngredient by remember { mutableStateOf("") }

    SobrouScaffold(title = "Sobrou o Quê?", onBack = onBack) {
        Spacer(Modifier.height(20.dp))

        // [2] Título e subtítulo
        Text(
            "Ingredientes encontrados",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Desmarque o que não quer usar",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(Modifier.height(16.dp))

        // [3] Lista
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(ingredients) { index, item ->
                // [4] Item: Checkbox + Text
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { ingredients[index] = item.copy(isSelected = !item.isSelected) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isSelected,
                            onCheckedChange = { checked -> ingredients[index] = item.copy(isSelected = checked) }
                        )
                        Text(item.name, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // [5] Adicionar ingrediente
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newIngredient,
                onValueChange = { newIngredient = it },
                placeholder = { Text("Adicionar ingrediente...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            FilledTonalIconButton(
                onClick = {
                    val nome = newIngredient.trim()
                    if (nome.isNotEmpty()) {
                        val posicao = ingredients.indexOfFirst { it.name.equals(nome, ignoreCase = true) }
                        if (posicao >= 0) {
                            ingredients[posicao] = ingredients[posicao].copy(isSelected = true)
                        } else {
                            ingredients.add(Ingredient(nome))
                        }
                        newIngredient = ""
                    }
                }
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Adicionar")
            }
        }

        Spacer(Modifier.height(16.dp))

        // [6] Gerar receitas
        Button(
            onClick = { onGenerateClick(ingredients.filter { it.isSelected }) },
            enabled = ingredients.any { it.isSelected },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Gerar receitas", style = MaterialTheme.typography.labelLarge)
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun IngredientsScreenPreview() {
    SobrouOQueTheme { IngredientsScreen(onBack = {}, onGenerateClick = {}) }
}
