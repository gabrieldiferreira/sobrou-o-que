package br.com.sobrouoque.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.sobrouoque.domain.Ingredient
import br.com.sobrouoque.ui.components.SobrouScaffold
import br.com.sobrouoque.ui.theme.SobrouOQueTheme

@Composable
fun IngredientsScreen(
    ingredients: List<Ingredient>,
    isDemo: Boolean,
    onBack: () -> Unit,
    onIngredientsChange: (List<Ingredient>) -> Unit,
    onGenerateClick: () -> Unit
) {
    var newIngredient by rememberSaveable { mutableStateOf("") }

    SobrouScaffold(title = "Sobrou o Quê?", onBack = onBack, modifier = Modifier.imePadding()) {
        Spacer(Modifier.height(20.dp))

        // [2] Título e subtítulo
        Text(
            if (isDemo) "Ingredientes de exemplo" else "Ingredientes encontrados",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            if (ingredients.isEmpty()) "Adicione os ingredientes que você tem." else "Desmarque o que não quer usar",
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
                        .toggleable(value = item.isSelected, role = Role.Checkbox) { checked ->
                            val updated = ingredients.toMutableList()
                            updated[index] = item.copy(isSelected = checked)
                            onIngredientsChange(updated)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isSelected,
                            onCheckedChange = null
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
                    val name = newIngredient.trim()
                    val existing = ingredients.indexOfFirst { it.name.equals(name, ignoreCase = true) }
                    val updated = ingredients.toMutableList()
                    if (existing >= 0) {
                        updated[existing] = updated[existing].copy(isSelected = true)
                    } else {
                        updated.add(Ingredient(name))
                    }
                    onIngredientsChange(updated)
                    newIngredient = ""
                },
                enabled = newIngredient.isNotBlank()
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Adicionar")
            }
        }

        Spacer(Modifier.height(16.dp))

        // [6] Gerar receitas
        Button(
            onClick = onGenerateClick,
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
    SobrouOQueTheme { IngredientsScreen(SampleData.ingredients, true, {}, {}, {}) }
}
