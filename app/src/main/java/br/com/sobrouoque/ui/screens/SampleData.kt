package br.com.sobrouoque.ui.screens

import br.com.sobrouoque.domain.Ingredient
import br.com.sobrouoque.domain.Recipe

/** Ingredientes e receitas do modo de demonstração. */
object SampleData {

    val ingredients = listOf(
        Ingredient("Ovos"),
        Ingredient("Tomate"),
        Ingredient("Queijo"),
        Ingredient("Alface"),
        Ingredient("Leite"),
        Ingredient("Cenoura")
    )

    val recipes = listOf(
        Recipe(
            id = 1,
            title = "Omelete de Caneca",
            prepTimeMinutes = 15,
            ingredients = listOf("2 ovos", "1 tomate picado", "Queijo a gosto", "Sal e orégano"),
            instructions = listOf(
                "Bata os ovos em uma caneca com um garfo.",
                "Misture o tomate picado, o queijo e o sal.",
                "Leve ao micro-ondas por 2 minutos."
            )
        ),
        Recipe(
            id = 2,
            title = "Salada Rápida",
            prepTimeMinutes = 25,
            ingredients = listOf("Alface", "2 tomates", "Cenoura ralada", "Azeite e sal"),
            instructions = listOf(
                "Lave e rasgue as folhas de alface.",
                "Corte os tomates e rale a cenoura.",
                "Tempere com azeite e sal na hora de servir."
            )
        ),
        Recipe(
            id = 3,
            title = "Ovos Mexidos Cremosos",
            prepTimeMinutes = 10,
            ingredients = listOf("3 ovos", "1 colher de leite", "Queijo ralado", "Sal"),
            instructions = listOf(
                "Bata os ovos com o leite e o sal.",
                "Cozinhe em fogo baixo mexendo sempre.",
                "Desligue, adicione o queijo e sirva."
            )
        )
    )

    fun recipesFor(chosen: List<Ingredient>): List<Recipe> {
        val selected = chosen.filter { it.isSelected }.map { it.name.lowercase() }.toSet()
        val required = mapOf(
            1 to setOf("ovos", "tomate", "queijo"),
            2 to setOf("alface", "tomate", "cenoura"),
            3 to setOf("ovos", "leite", "queijo")
        )
        return recipes.filter { selected.containsAll(required.getValue(it.id)) }
    }
}
